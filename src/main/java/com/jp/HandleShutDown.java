package com.jp;



public class HandleShutDown {

    GamePanel  gamePanel;

    public HandleShutDown(GamePanel gamePanel) {
        this.gamePanel = gamePanel;
    }
    public void reset() {
        gamePanel.reset();
    }
}
