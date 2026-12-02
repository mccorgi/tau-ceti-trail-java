package UI;

import model.GameSession;

//Observer interface
public interface GameListener {
    void onGameChanged(GameSession session);
}
