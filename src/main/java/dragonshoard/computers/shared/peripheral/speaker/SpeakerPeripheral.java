package dragonshoard.computers.shared.peripheral.speaker;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.api.lua.ILuaContext;
import dragonshoard.computers.api.lua.ILuaTask;
import dragonshoard.computers.api.lua.LuaException;
import dragonshoard.computers.api.peripheral.IComputerAccess;
import dragonshoard.computers.api.peripheral.IPeripheral;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import static dragonshoard.computers.core.apis.ArgumentHelper.getString;
import static dragonshoard.computers.core.apis.ArgumentHelper.optReal;

public class SpeakerPeripheral implements IPeripheral
{
    @Nullable
    private final TileSpeaker m_speaker;

    private long m_clock;
    private long m_lastPlayTime;
    private int m_notesThisTick;

    public SpeakerPeripheral(TileSpeaker speaker)
    {
        m_speaker = speaker;
        m_clock = 0;
        m_lastPlayTime = 0;
        m_notesThisTick = 0;
    }

    /**
     * Constructor for speaker peripherals which provide their own location,
     * such as pocket speakers.
     */
    protected SpeakerPeripheral()
    {
        m_speaker = null;
        m_clock = 0;
        m_lastPlayTime = 0;
        m_notesThisTick = 0;
    }

    public synchronized void update()
    {
        m_clock++;
        m_notesThisTick = 0;
    }

    @Nullable
    public Level getWorld()
    {
        return m_speaker == null ? null : m_speaker.getLevel();
    }

    @Nullable
    public BlockPos getPos()
    {
        return m_speaker == null ? null : m_speaker.getBlockPos();
    }

    // IPeripheral implementation

    @Override
    public boolean equals(@Nullable IPeripheral other)
    {
        return other instanceof SpeakerPeripheral otherSpeaker
            && otherSpeaker.m_speaker == m_speaker;
    }

    @Nonnull
    @Override
    public String getType()
    {
        return "speaker";
    }

    @Nonnull
    @Override
    public String[] getMethodNames()
    {
        return new String[] {
            "playSound",
            "playNote"
        };
    }

    @Nullable
    @Override
    public Object[] callMethod(
        @Nonnull IComputerAccess computerAccess,
        @Nonnull ILuaContext context,
        int methodIndex,
        @Nonnull Object[] args
    ) throws LuaException
    {
        switch (methodIndex)
        {
            case 0:
                return playSound(args, context, false);

            case 1:
                return playNote(args, context);

            default:
                throw new LuaException("Method index out of range!");
        }
    }

    @Nonnull
    private synchronized Object[] playNote(
        Object[] arguments,
        ILuaContext context
    ) throws LuaException
    {
        String name = getString(arguments, 0);
        float volume = (float)optReal(arguments, 1, 1.0);
        float pitch = (float)optReal(arguments, 2, 1.0);

        ResourceLocation resourceName = ResourceLocation.tryParse(
            "block.note_block." + name
        );

        if (resourceName == null
            || !ForgeRegistries.SOUND_EVENTS.containsKey(resourceName))
        {
            throw new LuaException(
                "Invalid instrument, \"" + arguments[0] + "\"!"
            );
        }

        Object[] returnValue = playSound(
            new Object[] {
                resourceName.toString(),
                (double)Math.min(volume, 3.0F),
                Math.pow(2.0F, (pitch - 12.0F) / 12.0F)
            },
            context,
            true
        );

        if (returnValue != null
            && returnValue.length > 0
            && returnValue[0] instanceof Boolean
            && (Boolean)returnValue[0])
        {
            m_notesThisTick++;
        }

        return returnValue;
    }

    @Nonnull
    private synchronized Object[] playSound(
        Object[] arguments,
        ILuaContext context,
        boolean isNote
    ) throws LuaException
    {
        String name = getString(arguments, 0);
        float volume = (float)optReal(arguments, 1, 1.0);
        float pitch = (float)optReal(arguments, 2, 1.0);

        ResourceLocation resourceName = ResourceLocation.tryParse(name);

        if (resourceName == null)
        {
            return new Object[] {false};
        }

        if (m_clock - m_lastPlayTime >= TileSpeaker.MIN_TICKS_BETWEEN_SOUNDS
            || (
                m_clock - m_lastPlayTime == 0
                && m_notesThisTick < DragonsComputers.maxNotesPerTick
                && isNote
            ))
        {
            SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(resourceName);

            if (sound == null)
            {
                return new Object[] {false};
            }

            Level world = getWorld();

            if (world == null)
            {
                return new Object[] {false};
            }

            BlockPos pos = getPos();

            if (pos == null)
            {
                return new Object[] {false};
            }

            float soundVolume = Math.min(volume, 3.0F);

            context.issueMainThreadTask(new ILuaTask()
            {
                @Nullable
                @Override
                public Object[] execute() throws LuaException
                {
                    world.playSound(
                        null,
                        pos,
                        sound,
                        SoundSource.RECORDS,
                        soundVolume,
                        pitch
                    );

                    return null;
                }
            });

            m_lastPlayTime = m_clock;
            return new Object[] {true};
        }

        return new Object[] {false};
    }
}