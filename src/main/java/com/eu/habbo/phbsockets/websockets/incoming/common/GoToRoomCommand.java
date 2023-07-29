package com.eu.habbo.phbsockets.websockets.incoming.common;

import com.eu.habbo.Emulator;
import com.eu.habbo.habbohotel.rooms.Room;
import com.eu.habbo.messages.outgoing.rooms.ForwardToRoomComposer;
import com.eu.habbo.phbsockets.websockets.clients.WebSocketClient;
import com.eu.habbo.phbsockets.websockets.incoming.IncomingWebMessage;

public class GoToRoomCommand extends IncomingWebMessage<GoToRoomCommand.JSONIrQuarto> {

    public GoToRoomCommand() {
        super(JSONIrQuarto.class);
    }

    @Override
    public void handle(WebSocketClient client, JSONIrQuarto message) {
       
        Room current_room = client.getHabbo().getHabboInfo().getCurrentRoom();
        Room new_room = Emulator.getGameEnvironment().getRoomManager().loadRoom(message.roomid);
        
        if (current_room != null) {
            if (current_room.getId() == new_room.getId()) {
                client.getHabbo().whisper(Emulator.getTexts().getValue("phbsockets.followuser.error"));
                return;
            }
        }

        if (current_room != null) {
            Emulator.getGameEnvironment().getRoomManager().logExit(client.getHabbo());

            current_room.removeHabbo(client.getHabbo(), true);

            client.getHabbo().getHabboInfo().setCurrentRoom(null);
        }

        Emulator.getGameEnvironment().getRoomManager().enterRoom(client.getHabbo(), new_room.getId(), "", true);

        client.getHabbo().getClient().sendResponse(new ForwardToRoomComposer(new_room.getId()));

    }

    static class JSONIrQuarto {
        Integer roomid;
    }
}
