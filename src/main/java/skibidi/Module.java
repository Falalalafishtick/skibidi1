package skibidi;

public enum Module {
    STUN_SLAM("Mace", "Stun Slam Trainer", "Times your axe hit to your mace hit"),
    SMASH("Mace", "Smash Meter", "Shows fall height on mace hits"),
    SWAP("Swap", "Swap Coach", "Times your manual swap before a hit"),
    SPEAR_CHARGE("Spear", "Charge Timer", "How long you have held your spear"),
    SPEAR_SPEED("Spear", "Speed Meter", "Current and best charge speed"),
    KEYS("HUD", "Keystrokes", "WASD and mouse buttons"),
    CPS("HUD", "CPS Counter", "Your clicks per second"),
    COOLDOWN("HUD", "Cooldown Bar", "Attack cooldown progress"),
    FEED("HUD", "Coach Feed", "Animated timing messages");

    public final String category, title, info;
    public boolean on = true;
    float anim = 1, hover = 0;

    Module(String category, String title, String info) {
        this.category = category;
        this.title = title;
        this.info = info;
    }
}
