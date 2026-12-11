package org.agmas.minetok.init;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.impl.attachment.AttachmentTargetImpl;
import net.fabricmc.fabric.impl.attachment.sync.AttachmentChange;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.impl.util.log.Log;
import net.fabricmc.loader.impl.util.log.LogCategory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.agmas.minetok.Minetok;
import org.agmas.minetok.messages.MessagesHandler;
import org.agmas.minetok.network.*;
import org.agmas.minetok.voicechat.MinetokVoicechatPlugin;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class ModPackets {
    public static void init() {
        PayloadTypeRegistry.clientboundPlay()
                .register(ClientboundPhoneNotificationPacket.TYPE, ClientboundPhoneNotificationPacket.CODEC);

        PayloadTypeRegistry.clientboundPlay()
                .register(ClientboundRecieveMessageListPacket.TYPE, ClientboundRecieveMessageListPacket.CODEC);

        PayloadTypeRegistry.serverboundPlay()
                .register(ServerboundCallPacket.TYPE, ServerboundCallPacket.CODEC);

        PayloadTypeRegistry.serverboundPlay()
                .register(ServerboundPhoneStatePacket.TYPE, ServerboundPhoneStatePacket.CODEC);

        PayloadTypeRegistry.serverboundPlay()
                .register(ServerboundRequestMessagesPacket.TYPE, ServerboundRequestMessagesPacket.CODEC);

        PayloadTypeRegistry.serverboundPlay()
                .register(ServerboundCallResponsePacket.TYPE, ServerboundCallResponsePacket.CODEC);

        PayloadTypeRegistry.serverboundPlay()
                .register(ServerboundSendMessagePacket.TYPE, ServerboundSendMessagePacket.CODEC);

        PayloadTypeRegistry.serverboundPlay()
                .register(ServerboundRingtoneSetPacket.TYPE, ServerboundRingtoneSetPacket.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ServerboundPhoneStatePacket.TYPE, (payload, context)->{
            CompoundTag updateTag = new CompoundTag();
            if (payload.phoneTag().contains("x")) {
                CompoundTag currentTag = context.player().getAttachedOrElse(ModAttachments.PHONE_STATE, new CompoundTag());
                currentTag.remove("mouse");
                currentTag.put("mouse", payload.phoneTag());
                updateTag = currentTag;
            } else {
                updateTag= payload.phoneTag();
            }
            context.player().setAttached(ModAttachments.PHONE_STATE, updateTag);
            //? if >1.19
            AttachmentTargetImpl attachmentTarget = ((AttachmentTargetImpl) context.player());

            //? if >=26.2 {
            attachmentTarget.fabric_syncChange(ModAttachments.PHONE_STATE, new AttachmentChange(attachmentTarget.fabric_getSyncTargetInfo(), ModAttachments.PHONE_STATE, updateTag));
            //? } else if =26.1 {
            /*attachmentTarget.fabric_syncChange(ModAttachments.PHONE_STATE, AttachmentChange.create(attachmentTarget.fabric_getSyncTargetInfo(), ModAttachments.PHONE_STATE, updateTag, attachmentTarget.fabric_getRegistryAccess()));
             *///? } else if =1.21.11 {
            /*attachmentTarget.fabric_syncChange(ModAttachments.PHONE_STATE, AttachmentChange.create(attachmentTarget.fabric_getSyncTargetInfo(), ModAttachments.PHONE_STATE, updateTag, attachmentTarget.fabric_getDynamicRegistryManager()));
             *///? } else if >1.21.1 {
            /*attachmentTarget.fabric_syncChange(ModAttachments.PHONE_STATE, new AttachmentSyncPayloadS2C(List.of(AttachmentChange.create(attachmentTarget.fabric_getSyncTargetInfo(), ModAttachments.PHONE_STATE, updateTag, attachmentTarget.fabric_getDynamicRegistryManager()))));
             *///? }
        });

        ServerPlayNetworking.registerGlobalReceiver(ServerboundRingtoneSetPacket.TYPE, (payload, context)->{
            context.player().setAttached(ModAttachments.SAVED_RINGTONE, Identifier.parse(payload.ringtoneSoundId()));
        });

        ServerPlayNetworking.registerGlobalReceiver(ServerboundRequestMessagesPacket.TYPE, (payload, context)->{
            if (payload.page() == -1) {
                for (UUID contact : Minetok.messagesHandler.getContacts(context.player().getUUID())) {
                    List<NetMessage> messages = Minetok.messagesHandler.readMessages(context.player(), contact, 0);
                    if (!messages.isEmpty())
                        context.responseSender().sendPacket(new ClientboundRecieveMessageListPacket(contact.toString(), messages.subList(0,1),false));
                }
            } else {
                List<NetMessage> messages = Minetok.messagesHandler.readMessages(context.player(), UUID.fromString(payload.UUID()), payload.page());

                if (Minetok.messagesHandler.isRightHand(context.player().getUUID(), UUID.fromString(payload.UUID()))) {
                    List<NetMessage> transformedMessages = List.of();
                    for (NetMessage message : messages) {
                        transformedMessages.add(new NetMessage(!message.receiving(), message.timestamp(), message.message()));
                    }
                    messages = transformedMessages;
                }

                context.responseSender().sendPacket(new ClientboundRecieveMessageListPacket(payload.UUID(), messages,false));
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(ServerboundSendMessagePacket.TYPE, (payload, context)->{
            NetMessage msg = new NetMessage(false, Instant.now().toEpochMilli(), Component.literal(payload.s()));
            Minetok.messagesHandler.writeMessage(context.player(), UUID.fromString(payload.uuid()), msg);
            ServerPlayNetworking.send(context.player(), new ClientboundRecieveMessageListPacket(payload.uuid(), List.of(msg), true));

            ServerPlayer player = context.server().getPlayerList().getPlayer(UUID.fromString(payload.uuid()));
            if (player != null) {
                ServerPlayNetworking.send(player, new ClientboundRecieveMessageListPacket(context.player().getStringUUID(), List.of(new NetMessage(true, msg.timestamp(), msg.message())), true));
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(ServerboundCallResponsePacket.TYPE, (payload, context)->{
            if (context.player().getAttached(ModAttachments.RINGING_ATTACHMENT_TYPE) == null) return;

            ServerPlayer otherPlayer = context.server().getPlayerList().getPlayer(context.player().getAttached(ModAttachments.RINGING_ATTACHMENT_TYPE).callingId);

            if (otherPlayer != null) {
                if (payload.accept() && context.player().getAttached(ModAttachments.RINGING_ATTACHMENT_TYPE).recieving) {
                    if (FabricLoader.getInstance().isModLoaded("voicechat_api")) {
                        MinetokVoicechatPlugin.acceptRing(otherPlayer, context.player());
                    }
                }
                otherPlayer.removeAttached(ModAttachments.RINGING_ATTACHMENT_TYPE);
            }
            context.player().removeAttached(ModAttachments.RINGING_ATTACHMENT_TYPE);
        });

        ServerPlayNetworking.registerGlobalReceiver(ServerboundCallPacket.TYPE, (payload, context)->{
            handleRingRequest(context.player(), UUID.fromString(payload.playerUUID()), context.server());
        });
    }

    public static void handleRingRequest(ServerPlayer sender, UUID reciever,  MinecraftServer server) {
        if (FabricLoader.getInstance().isModLoaded("voicechat_api")) {
            ServerPlayer receivingPlayer = server.getPlayerList().getPlayer(reciever);
            if (receivingPlayer == null) {
                ServerPlayNetworking.send(sender, new ClientboundPhoneNotificationPacket(true, Component.translatable("phone.error.receiver_offline")));
                return;
            }
            if (receivingPlayer.getAttached(ModAttachments.RINGING_ATTACHMENT_TYPE) != null) {
                ServerPlayNetworking.send(sender, new ClientboundPhoneNotificationPacket(false, Component.translatable("phone.error.receiver_busy")));
                return;
            }
            MinetokVoicechatPlugin.ringPlayer(sender,receivingPlayer);
        } else {
            ServerPlayNetworking.send(sender, new ClientboundPhoneNotificationPacket(true, Component.translatable("phone.error.server_missing_mod", "Simple Voicechat")));
        }
    }
}
