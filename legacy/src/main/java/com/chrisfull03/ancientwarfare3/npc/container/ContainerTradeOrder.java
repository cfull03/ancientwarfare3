package com.chrisfull03.ancientwarfare3.npc.container;


import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import com.chrisfull03.ancientwarfare3.core.container.ContainerBase;
import com.chrisfull03.ancientwarfare3.core.util.EntityTools;
import com.chrisfull03.ancientwarfare3.npc.init.AWNPCItems;
import com.chrisfull03.ancientwarfare3.npc.orders.TradeOrder;

public class ContainerTradeOrder extends ContainerBase {

    private EnumHand hand;
    public final TradeOrder orders;

    public ContainerTradeOrder(EntityPlayer player, int x, int y, int z) {
        super(player);
        this.hand = EntityTools.getHandHoldingItem(player, AWNPCItems.TRADE_ORDER);
        orders = TradeOrder.getTradeOrder(player.getHeldItem(hand));

        addPlayerSlots((256 - (9 * 18)) / 2, 240 - 4 - 8 - 4 * 18, 4);
    }

    @Override
    public void handlePacketData(NBTTagCompound tag) {
        if (tag.hasKey("tradeOrder")) {
            orders.deserializeNBT(tag.getCompoundTag("tradeOrder"));
        }
    }

    @Override
    public void onContainerClosed(EntityPlayer par1EntityPlayer) {
        if (!player.world.isRemote) {
            orders.write(player.getHeldItem(hand));
        }
        super.onContainerClosed(par1EntityPlayer);
    }

    public void onClose() {
        NBTTagCompound outer = new NBTTagCompound();
        outer.setTag("tradeOrder", orders.serializeNBT());
        sendDataToServer(outer);
    }
}
