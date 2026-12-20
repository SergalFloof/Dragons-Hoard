package dragonshoard.computers.client.gui.widgets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;

public class WidgetContainer extends Widget
{
    private final ArrayList<Widget> m_widgets;
    private Widget m_modalWidget;

    public WidgetContainer(int x, int y, int w, int h)
    {
        super(x, y, w, h);
        m_widgets = new ArrayList<>();
        m_modalWidget = null;
    }

    public void addWidget(Widget widget)
    {
        m_widgets.add(widget);
        widget.setParent(this);
    }

    public void setModalWidget(Widget widget)
    {
        m_modalWidget = widget;

        if (widget != null)
        {
            widget.setParent(this);
        }
    }

    public Widget getModalWidget()
    {
        return m_modalWidget;
    }

    @Override
    public void update()
    {
        for (Widget widget : m_widgets)
        {
            widget.update();
        }

        if (m_modalWidget != null)
        {
            m_modalWidget.update();
        }
    }

    @Override
    public void draw(
    		Minecraft mc,
            GuiGraphics graphics,
            int xOrigin,
            int yOrigin,
            int mouseX,
            int mouseY
    )
    {
        for (Widget widget : m_widgets)
        {
            if (widget.isVisible())
            {
                widget.draw(mc,
                    graphics,
                    xOrigin + getXPosition(),
                    yOrigin + getYPosition(),
                    m_modalWidget == null ? mouseX - getXPosition() : -99,
                    m_modalWidget == null ? mouseY - getYPosition() : -99
                );
            }
        }

        if (m_modalWidget != null && m_modalWidget.isVisible())
        {
            graphics.pose().pushPose();

            try
            {
                graphics.pose().translate(0.0D, 0.0D, 200.0D);

                m_modalWidget.draw(mc,
                    graphics,
                    xOrigin + getXPosition(),
                    yOrigin + getYPosition(),
                    mouseX - getXPosition(),
                    mouseY - getYPosition()
                );
            }
            finally
            {
                graphics.pose().popPose();
            }
        }
    }

    @Override
    public void drawForeground(
    		Minecraft mc,
            GuiGraphics graphics,
            int xOrigin,
            int yOrigin,
            int mouseX,
            int mouseY
    )
    {
        for (Widget widget : m_widgets)
        {
            if (widget.isVisible())
            {
                widget.drawForeground(mc,
                    graphics,
                    xOrigin + getXPosition(),
                    yOrigin + getYPosition(),
                    m_modalWidget == null ? mouseX - getXPosition() : -99,
                    m_modalWidget == null ? mouseY - getYPosition() : -99
                );
            }
        }

        if (m_modalWidget != null && m_modalWidget.isVisible())
        {
            graphics.pose().pushPose();

            try
            {
                graphics.pose().translate(0.0D, 0.0D, 200.0D);

                m_modalWidget.drawForeground(mc,
                    graphics,
                    xOrigin + getXPosition(),
                    yOrigin + getYPosition(),
                    mouseX - getXPosition(),
                    mouseY - getYPosition()
                );
            }
            finally
            {
                graphics.pose().popPose();
            }
        }
    }

    @Override
    public void modifyMousePosition(MousePos pos)
    {
        pos.x -= getXPosition();
        pos.y -= getYPosition();

        if (m_modalWidget == null)
        {
            for (Widget widget : m_widgets)
            {
                if (widget.isVisible())
                {
                    widget.modifyMousePosition(pos);
                }
            }
        }
        else if (m_modalWidget.isVisible())
        {
            m_modalWidget.modifyMousePosition(pos);
        }

        pos.x += getXPosition();
        pos.y += getYPosition();
    }

    @Override
    public boolean suppressItemTooltips(
        Minecraft mc,
        int xOrigin,
        int yOrigin,
        int mouseX,
        int mouseY
    )
    {
        if (m_modalWidget == null)
        {
            for (Widget widget : m_widgets)
            {
                if (widget.isVisible() && widget.suppressItemTooltips(
                    mc,
                    xOrigin + getXPosition(),
                    yOrigin + getYPosition(),
                    mouseX - getXPosition(),
                    mouseY - getYPosition()
                ))
                {
                    return true;
                }
            }
        }
        else if (m_modalWidget.isVisible())
        {
            return m_modalWidget.suppressItemTooltips(
                mc,
                xOrigin + getXPosition(),
                yOrigin + getYPosition(),
                mouseX - getXPosition(),
                mouseY - getYPosition()
            );
        }

        return false;
    }

    @Override
    public boolean suppressKeyPress(char c, int k)
    {
        if (m_modalWidget == null)
        {
            for (Widget widget : m_widgets)
            {
                if (widget.isVisible() && widget.suppressKeyPress(c, k))
                {
                    return true;
                }
            }
        }
        else if (m_modalWidget.isVisible())
        {
            return m_modalWidget.suppressKeyPress(c, k);
        }

        return false;
    }

    @Override
    public void handleMouseInput(int mouseX, int mouseY)
    {
        if (m_modalWidget == null)
        {
            for (Widget widget : m_widgets)
            {
                if (widget.isVisible())
                {
                    widget.handleMouseInput(
                        mouseX - getXPosition(),
                        mouseY - getYPosition()
                    );
                }
            }
        }
        else if (m_modalWidget.isVisible())
        {
            m_modalWidget.handleMouseInput(
                mouseX - getXPosition(),
                mouseY - getYPosition()
            );
        }
    }

    @Override
    public void handleKeyboardInput()
    {
        if (m_modalWidget == null)
        {
            for (Widget widget : m_widgets)
            {
                if (widget.isVisible())
                {
                    widget.handleKeyboardInput();
                }
            }
        }
        else if (m_modalWidget.isVisible())
        {
            m_modalWidget.handleKeyboardInput();
        }
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton)
    {
        if (m_modalWidget == null)
        {
            for (Widget widget : m_widgets)
            {
                if (widget.isVisible())
                {
                    widget.mouseClicked(
                        mouseX - getXPosition(),
                        mouseY - getYPosition(),
                        mouseButton
                    );
                }
            }
        }
        else if (m_modalWidget.isVisible())
        {
            m_modalWidget.mouseClicked(
                mouseX - getXPosition(),
                mouseY - getYPosition(),
                mouseButton
            );
        }
    }

    @Override
    public void keyTyped(char c, int k)
    {
        if (m_modalWidget == null)
        {
            for (Widget widget : m_widgets)
            {
                if (widget.isVisible())
                {
                    widget.keyTyped(c, k);
                }
            }
        }
        else if (m_modalWidget.isVisible())
        {
            m_modalWidget.keyTyped(c, k);
        }
    }
}