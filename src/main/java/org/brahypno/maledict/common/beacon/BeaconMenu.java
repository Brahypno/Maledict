package org.brahypno.maledict.common.beacon;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.flag.FeatureFlags;
import net.neoforged.neoforge.registries.*;
import org.brahypno.maledict.Maledict;
import java.util.*;
import static org.brahypno.maledict.common.beacon.BlightedBeacon.Power;

public final class BeaconMenu extends AbstractContainerMenu {
    public static final DeferredRegister<MenuType<?>> TYPES = DeferredRegister.create(Registries.MENU, Maledict.MODID);
    public static final DeferredHolder<MenuType<?>, MenuType<BeaconMenu>> TYPE = TYPES.register("blighted_beacon",
            () -> new MenuType<>(BeaconMenu::new, FeatureFlags.DEFAULT_FLAGS));
    private final BlightedBeacon beacon;
    private final List<Power> draft = new ArrayList<>();
    private Power target;
    private final ContainerData data = new SimpleContainerData(7);
    public BeaconMenu(int id, Inventory inventory) { this(id,inventory,null); }
    BeaconMenu(int id, Inventory inventory, BlightedBeacon beacon) {
        super(TYPE.get(),id);
        this.beacon=beacon;
        if (beacon != null) { draft.addAll(beacon.selected); target=beacon.target; }
        addDataSlots(data);
        for (int row=0;row<3;row++) for(int col=0;col<9;col++)
            addSlot(new Slot(inventory,col+9*row+9,36+18*col,137+18*row));
        for(int i=0;i<9;i++) addSlot(new Slot(inventory,i,36+18*i,195));
    }
    @Override public void broadcastChanges() {
        if (beacon != null) {
            data.set(0,beacon.tier); data.set(1,beacon.slots()); data.set(2,(int)beacon.grief);
            data.set(3,(int)beacon.stored); data.set(4,(int)beacon.capacity);
            int order=0;
            for (Power p:draft) order=order*8+p.ordinal()+1;
            data.set(5,order); data.set(6,target==null ? -1 : target.ordinal());
        }
        super.broadcastChanges();
    }
    public int value(int index) { return data.get(index); }
    public int rank(int id) {
        int order=value(5), rank=0;
        while(order>0) { rank++; order/=8; }
        for(order=value(5);order>0;order/=8,rank--) if(order%8==id+1) return rank;
        return 0;
    }
    @Override public boolean clickMenuButton(Player player,int id) {
        if (beacon==null || !stillValid(player)) return false;
        beacon.refreshTier();
        if (beacon.grief<80 || beacon.slots()==0) return false;
        if (id>=0 && id<5) {
            Power p=Power.values()[id];
            if (!draft.remove(p) && draft.size()<beacon.slots()) draft.add(p);
            if (!draft.contains(target) || !draft.contains(Power.GRIEF)) target=null;
        } else if (id==5 && draft.contains(Power.GRIEF)) {
            var choices=new ArrayList<>(draft); choices.remove(Power.GRIEF); choices.add(null);
            target=choices.get((choices.indexOf(target)+1)%choices.size());
        } else if (id==6 && draft.size()<=beacon.slots()) {
            beacon.selected.clear(); beacon.selected.addAll(draft);
            if (target!=beacon.target) beacon.boostedTicks=0;
            beacon.target=target; beacon.setChanged(); player.closeContainer();
        } else return false;
        return true;
    }
    @Override public boolean stillValid(Player player) {
        return beacon==null || !beacon.isRemoved() && beacon.getLevel()==player.level() &&
                beacon.getBlockPos().distToCenterSqr(player.position())<=64;
    }
    @Override public ItemStack quickMoveStack(Player player,int index) { return ItemStack.EMPTY; }
}
