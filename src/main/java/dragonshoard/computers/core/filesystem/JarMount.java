/*
 * This file is part of ComputerCraft - http://www.computercraft.info
 * Copyright Daniel Ratcliffe, 2011-2017. Do not distribute without permission.
 * Send enquiries to dratcliffe@gmail.com
 */

package dan200.computercraft.core.filesystem;

import dan200.computercraft.api.filesystem.IMount;

import javax.annotation.Nonnull;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class JarMount implements IMount
{    
    private class FileInZip
    {
        private String m_path;
        private boolean m_directory;
        private long m_size;
        private Map<String, FileInZip> m_children;
        
        public FileInZip( String path, boolean directory, long size )
        {
            m_path = path;
            m_directory = directory;
            m_size = m_directory ? 0 : size;
            m_children = new LinkedHashMap<>();
        }
        
        public String getPath()
        {
            return m_path;
        }
        
        public boolean isDirectory()
        {
            return m_directory;
        }
                
        public long getSize()
        {
            return m_size;
        }
        
        public void list( List<String> contents )
        {
            contents.addAll( m_children.keySet() );
        }
                
        public void insertChild( FileInZip child )
        {
            String localPath = FileSystem.toLocal( child.getPath(), m_path );
            m_children.put( localPath, child );
        }

        public FileInZip getFile( String path ) 
        {
            // If we've reached the target, return this
            if( path.equals( m_path ) )
            {
                return this;
            }
            
            // Otherwise, get the next component of the path
            String localPath = FileSystem.toLocal( path, m_path );
            int slash = localPath.indexOf("/");
            if( slash >= 0 )
            {
                localPath = localPath.substring( 0, slash );
            }

            // And recurse down using it
            FileInZip subFile = m_children.get( localPath );
            if( subFile != null )
            {
                return subFile.getFile( path );
            }
            
            return null;
        }
        
        public FileInZip getParent( String path )
        {
            if( path.length() == 0 )
            {
                return null;
            }
            
            FileInZip file = getFile( FileSystem.getDirectory( path ) );
            if( file.isDirectory() )
            {
                return file;
            }
            return null;
        }
    }
    
    private ZipFile m_zipFile;
    private FileInZip m_root;
    private String m_rootPath;

    public JarMount( File jarFile, String subPath ) throws IOException
    {
        if( !jarFile.exists() || jarFile.isDirectory() )
        {
            throw new FileNotFoundException();
        }
        
        // Open the zip file
        try
        {
            m_zipFile = new ZipFile( jarFile );
        }
        catch( Exception e )
        {
            throw new IOException( "Error loading zip file" );
        }
    
        // ZIP directory entries end with a slash, while callers conventionally
        // pass resource paths without one. Accept either form.
        String rootEntryPath = subPath.endsWith( "/" ) ? subPath : subPath + "/";
        ZipEntry rootEntry = m_zipFile.getEntry( rootEntryPath );
        if( rootEntry == null )
        {
            rootEntry = m_zipFile.getEntry( subPath );
        }

        // Some ZIP writers omit explicit directory entries. In that case,
        // accept the mount when at least one entry exists beneath the path.
        boolean hasChildren = false;
        Enumeration<? extends ZipEntry> checkEntries = m_zipFile.entries();
        while( checkEntries.hasMoreElements() )
        {
            if( checkEntries.nextElement().getName().startsWith( rootEntryPath ) )
            {
                hasChildren = true;
                break;
            }
        }

        if( (rootEntry == null || !rootEntry.isDirectory()) && !hasChildren )
        {
            m_zipFile.close();
            throw new IOException( "Zip does not contain directory: " + subPath );
        }

        m_root = new FileInZip( "", true, 0 );
        m_rootPath = subPath;

        Enumeration<? extends ZipEntry> zipEntries = m_zipFile.entries();
        while( zipEntries.hasMoreElements() )
        {
            ZipEntry entry = zipEntries.nextElement();
            String entryName = entry.getName();

            if( entryName.startsWith( rootEntryPath ) )
            {
                String localPath = FileSystem.toLocal( entryName, subPath );
                if( !localPath.isEmpty() )
                {
                    if( entry.isDirectory() )
                    {
                        ensureDirectory( localPath );
                    }
                    else
                    {
                        int slash = localPath.lastIndexOf( "/" );
                        String parentPath = slash < 0 ? "" : localPath.substring( 0, slash );
                        FileInZip parent = ensureDirectory( parentPath );
                        parent.insertChild( new FileInZip( localPath, false, entry.getSize() ) );
                    }
                }
            }
        }
    }
    
    private FileInZip ensureDirectory( String path )
    {
        if( path.isEmpty() )
        {
            return m_root;
        }

        FileInZip existing = m_root.getFile( path );
        if( existing != null )
        {
            return existing;
        }

        int slash = path.lastIndexOf( "/" );
        String parentPath = slash < 0 ? "" : path.substring( 0, slash );
        FileInZip parent = ensureDirectory( parentPath );
        FileInZip directory = new FileInZip( path, true, 0 );
        parent.insertChild( directory );
        return directory;
    }

    // IMount implementation
    
    @Override
    public boolean exists( @Nonnull String path ) throws IOException
    {
        FileInZip file = m_root.getFile( path );
        return file != null;
    }
    
    @Override
    public boolean isDirectory( @Nonnull String path ) throws IOException
    {
        FileInZip file = m_root.getFile( path );
        if( file != null )
        {
            return file.isDirectory();
        }
        return false;
    }
    
    @Override
    public void list( @Nonnull String path, @Nonnull List<String> contents ) throws IOException
    {
        FileInZip file = m_root.getFile( path );
        if( file != null && file.isDirectory() )
        {
            file.list( contents );
        }
        else
        {
            throw new IOException(  "/" + path + ": Not a directory" );
        }
    }
    
    @Override
    public long getSize( @Nonnull String path ) throws IOException
    {
        FileInZip file = m_root.getFile( path );
        if( file != null )
        {
            return file.getSize();
        }
        throw new IOException(  "/" + path + ": No such file" );
    }

    @Nonnull
    @Override
    public InputStream openForRead( @Nonnull String path ) throws IOException
    {
        FileInZip file = m_root.getFile( path );
        if( file != null && !file.isDirectory() )
        {
            try
            {
                String fullPath = m_rootPath;
                if( path.length() > 0 )
                {
                    fullPath = fullPath + "/" + path;
                }
                ZipEntry entry = m_zipFile.getEntry( fullPath );
                if( entry != null )
                {
                    return m_zipFile.getInputStream( entry );
                }
            }
            catch( Exception e )
            {
                // treat errors as non-existance of file
            }
        }
        throw new IOException(  "/" + path  + ": No such file" );
    }
}
