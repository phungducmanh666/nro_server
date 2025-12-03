package game.server.application.data.client;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder
@ToString
public class ClientDeviceInfo {
    private int clientType;
    private int zoomLevel;
    private boolean isGps;
    private int width;
    private int height;
    private boolean isQwerty;
    private boolean isTouch;
    private String platform;
}
