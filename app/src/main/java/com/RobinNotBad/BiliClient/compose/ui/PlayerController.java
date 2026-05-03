package com.RobinNotBad.BiliClient.compose.ui;

/**
 * 播放器控制栏接口 — PlayerActivity 实现此接口，Compose 层通过它操作播放器
 */
public interface PlayerController {
    boolean isPlaying();
    boolean isPrepared();
    boolean isLiveMode();
    boolean isAudioOnlyMode();
    long getDuration();
    long getCurrentPosition();
    String getVideoTitle();
    boolean isDanmakuVisible();
    String getOnlineNumber();
    String getSubtitleText();
    float getCurrentSpeed();
    int getSpeedIndex();
    float[] getSpeedValues();
    String[] getSpeedStrs();

    void togglePlayPause();
    void seekTo(long position);
    void toggleDanmaku();
    void toggleLoop();
    void toggleRotate();
    void showSubtitleSelector();
    void showQualitySelector();
    void showPageSelector();
    void showSpeedSelector();
    void showDanmakuSend();
    void showViewpointSelector();
    void adjustVolume(int delta);
    void setSpeed(float speed);
    void finishPlayer();
}
