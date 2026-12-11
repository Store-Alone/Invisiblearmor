package dev.armorhide;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment;

/**
 * Mencegat packet ENTITY_EQUIPMENT yang dikirim server ke viewer.
 * Kalau slot armor milik player itu di-off, itemnya diganti kosong.
 * Inventory asli tidak disentuh (proteksi & durability tetap normal).
 */
public final class EquipmentPacketListener extends PacketListenerAbstract {

    private final HideManager manager;

    public EquipmentPacketListener(HideManager manager) {
        super(PacketListenerPriority.NORMAL);
        this.manager = manager;
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        if (event.getPacketType() != PacketType.Play.Server.ENTITY_EQUIPMENT) {
            return;
        }

        WrapperPlayServerEntityEquipment packet = new WrapperPlayServerEntityEquipment(event);
        int entityId = packet.getEntityId();

        boolean changed = false;
        for (Equipment equipment : packet.getEquipment()) {
            ArmorSlot slot = ArmorSlot.fromPacketSlot(equipment.getSlot());
            if (slot != null && manager.isHidden(entityId, slot)) {
                equipment.setItem(ItemStack.EMPTY);
                changed = true;
            }
        }

        if (changed) {
            event.markForReEncode(true);
        }
    }
}
