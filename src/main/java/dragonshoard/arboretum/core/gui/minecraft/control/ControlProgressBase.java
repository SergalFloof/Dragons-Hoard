package dragonshoard.arboretum.core.gui.minecraft.control;

import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.power.IProcess;
import dragonshoard.arboretum.core.machines.power.ProcessInfo;
import dragonshoard.core.util.Translator;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.text.NumberFormat;

public class ControlProgressBase extends Control {

    protected float progress;

    public ControlProgressBase(
            final IWidget parent,
            final int x,
            final int y,
            final int w,
            final int h
    ) {
        super(parent, x, y, w, h);
        this.progress = 0.0F;
        this.addAttribute(Attribute.MOUSE_OVER);
    }

    public static String convertTime(final int time) {
        int seconds = (int) (time / 20.0F);
        int minutes = 0;

        while (seconds >= 60) {
            ++minutes;
            seconds -= 60;
        }

        String result = "";

        if (minutes > 0) {
            result = minutes + " minute" + (minutes == 1 ? "" : "s");
        }

        if (seconds > 0) {
            if (!result.isEmpty()) {
                result += " ";
            }

            result += seconds + " second" + (seconds == 1 ? "" : "s");
        }

        return result;
    }

    public void setProgress(final float progress) {
        this.progress = Math.max(0.0F, Math.min(1.0F, progress));
    }

    protected ProcessInfo getProcess() {
        return Window.get(this).getContainer().getProcessInfo();
    }

    @Override
    public void onUpdateClient() {
        final ProcessInfo process = this.getProcess();

        if (process != null) {
            this.setProgress(process.getCurrentProgress() / 100.0F);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getHelpTooltip(
            final Tooltip tooltip,
            TooltipFlag tooltipFlag
    ) {
        final ProcessInfo process = this.getProcess();

        if (process == null) {
            return;
        }

        tooltip.add(
        		Translator.translateToLocal(
        				Constants.ARBORETUM_LANG_PREFIX + "." +
                        "gui.progress.title"
                )
        );

        if (this.progress == 0.0F) {
            tooltip.add(
            		Translator.translateToLocal(
                            Constants.ARBORETUM_LANG_PREFIX + "." +
                            "gui.progress.no.progress"
                    )
            );
        } else if (process.getProcessTime() > 0) {
            final IProcess machineProcess = Machine.getMachine(
                    Window.get(this).getInventory()
            ).getInterface(IProcess.class);

            String percentProgress = Translator.getPercentFormat().format(
                    (int) process.getCurrentProgress() / 100.0
            );

            tooltip.add(
                    machineProcess.getTooltip()
                            + " (" + percentProgress + ')'
            );
        } else {
            tooltip.add(
            		Translator.translateToLocal(
            				Constants.ARBORETUM_LANG_PREFIX + "." +
                            "gui.progress.in.progress"
                    )
            );
        }

        if (tooltipFlag.isAdvanced()) {
            NumberFormat numberFormat = Translator.getNumberFormat();

            if (process.getProcessTime() > 0) {
                String timeLeft = convertTime(
                        (int) (
                                (1.0F - this.progress)
                                        * process.getProcessTime()
                        )
                );

                tooltip.add(
                        ChatFormatting.GRAY
                                + Translator.translateToLocalFormatted(
                                		Constants.ARBORETUM_LANG_PREFIX + "." +
                                        "gui.progress.time.left",
                                        timeLeft
                                )
                );

                String timeTotal = convertTime(
                        process.getProcessTime()
                );

                tooltip.add(
                        ChatFormatting.GRAY
                                + Translator.translateToLocalFormatted(
                                		Constants.ARBORETUM_LANG_PREFIX + "." +
                                        "gui.progress.time.total",
                                        timeTotal
                                )
                );

                String energyCostTotal = numberFormat.format(
                        process.getProcessEnergy() * 10
                );

                tooltip.add(
                        ChatFormatting.GRAY
                                + Translator.translateToLocalFormatted(
                                		Constants.ARBORETUM_LANG_PREFIX + "." +
                                        "gui.progress.energy.cost.total",
                                        energyCostTotal
                                )
                );
            } else {
                String energyCostPerTick = numberFormat.format(
                        process.getEnergyPerTick() * 10.0F
                );

                tooltip.add(
                        ChatFormatting.GRAY
                                + Translator.translateToLocalFormatted(
                                		Constants.ARBORETUM_LANG_PREFIX + "." +
                                        "gui.energy.cost.per.tick",
                                        energyCostPerTick
                                )
                );
            }
        }
    }

    @Override
    public boolean showBasicHelpTooltipsByDefault() {
        return true;
    }
}