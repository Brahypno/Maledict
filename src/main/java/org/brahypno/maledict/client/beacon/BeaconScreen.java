package org.brahypno.maledict.client.beacon;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.brahypno.maledict.common.beacon.BeaconMenu;

final class BeaconScreen extends AbstractContainerScreen<BeaconMenu> {
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("minecraft","textures/gui/container/beacon.png");
    private final Button[] buttons=new Button[7];
    BeaconScreen(BeaconMenu menu, Inventory inventory, Component title) {
        super(menu,inventory,title); imageWidth=230; imageHeight=219;
    }
    private Component label(int i,Object... args) { return Component.translatable("gui.maledict.beacon."+i,args); }
    @Override protected void init() {
        super.init();
        for(int i=0;i<7;i++) {
            final int id=i;
            int x=i<5 ? 9+(i%2)*104 : i==5 ? 113 : 201;
            int y=i<5 ? 39+(i/2)*23 : i==5 ? 85 : 109;
            if (i<5) {
                buttons[i]=addRenderableWidget(new PowerButton(id,leftPos+x,topPos+y));
                continue;
            }
            buttons[i]=addRenderableWidget(Button.builder(Component.empty(),b ->
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id))
                    .bounds(leftPos+x,topPos+y,i==6 ? 20 : 101,20).build());
        }
        refresh();
    }
    private final class PowerButton extends Button {
        private final int id;
        private final net.minecraft.world.item.ItemStack icon;

        PowerButton(int id, int x, int y) {
            super(x,y,102,22,label(id),button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id),DEFAULT_NARRATION);
            this.id=id;
            icon=new net.minecraft.world.item.ItemStack(switch(id) {
                case 0 -> org.brahypno.maledict.registry.MaledictItems.UMBRAL_SPIRITED_GLASS.get();
                case 1 -> net.minecraft.world.item.Items.TOTEM_OF_UNDYING;
                case 2 -> org.brahypno.maledict.registry.MaledictItems.BLIGHTED_STAR.get();
                case 3 -> net.minecraft.world.item.Items.CLOCK;
                default -> net.minecraft.world.item.Items.CRYING_OBSIDIAN;
            });
            setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("gui.maledict.beacon.tip."+id)));
        }

        @Override public void renderWidget(GuiGraphics g,int mouseX,int mouseY,float partial) {
            int rank=menu.rank(id);
            int column=!active ? 2 : rank>0 ? 1 : isHoveredOrFocused() ? 3 : 0;
            g.blit(TEXTURE,getX(),getY(),column*22,219,22,22);
            g.renderItem(icon,getX()+3,getY()+3);
            if (rank>0) g.drawString(font,Integer.toString(rank),getX()+15,getY()+13,0xffffff,true);
            g.drawString(font,label(id),getX()+25,getY()+7,active ? 0x343039 : 0x777477,false);
        }
    }

    @Override protected void containerTick() { super.containerTick(); refresh(); }
    private void refresh() {
        int selected=0;
        for (int id=0;id<5;id++) if (menu.rank(id)>0) selected++;
        for(int i=0;i<5;i++) {
            int rank=menu.rank(i);
            buttons[i].setMessage(rank==0 ? label(i) : Component.literal(rank+" · ").append(label(i)));
            buttons[i].active=menu.value(2)>=80 && menu.value(1)>0 &&
                    (rank>0 || selected<menu.value(1));
        }
        int target=menu.value(6);
        buttons[5].setMessage(target<0 ? label(5) : label(6,label(target)));
        buttons[5].active=menu.rank(2)>0 && menu.value(1)>0;
        buttons[6].setMessage(Component.literal("✔"));
        buttons[6].active=menu.value(2)>=80 && menu.value(1)>0 && selected<=menu.value(1);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my) {
        g.blit(TEXTURE,leftPos,topPos,0,0,imageWidth,imageHeight);
        g.fill(leftPos+5,topPos+5,leftPos+225,topPos+133,0xffc6c6c6);
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y) {
        g.drawString(font,title,9,8,0x343039,false);
        g.drawString(font,label(7,menu.value(0),menu.value(1)),112,8,0x343039,false);
        g.drawString(font,label(8,menu.value(2),menu.value(3)),9,24,0x403749,false);
        g.drawString(font,label(9,menu.value(4)),9,115,0x403749,false);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial) {
        renderBackground(g); super.render(g,mx,my,partial); renderTooltip(g,mx,my);
    }
}
