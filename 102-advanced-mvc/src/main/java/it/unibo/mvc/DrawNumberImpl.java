package it.unibo.mvc;

import java.util.Objects;
import java.util.Random;

/**
 * Implementation of DrawNumber.
 */
public final class DrawNumberImpl implements DrawNumber {
    private int choice;
    private final Configuration setting;
    private int remainingAttempts;
    private final Random random = new Random();

    /**
     * Constructor that utilize a configuration file.
     * 
     *  @param setting The configuration for the application
     *  @throws IllegalStateException if the configuration is not consistent
     */
    public DrawNumberImpl(final Configuration setting) {
        Objects.requireNonNull(setting, "YOU CAN'T HAVE A NULL CONFIGURATION");
        if (!setting.isConsistent()) {
            throw new IllegalStateException("YOU MUST USE A CONSISTENT CONFIGURATION");
        }
        this.setting = setting;
        this.reset();
    }

    @Override
    public void reset() {
        this.remainingAttempts = setting.getAttempts();
        this.choice = setting.getMin() + random.nextInt(setting.getMax() - setting.getMin() + 1);
    }

    @Override
    public DrawResult attempt(final int n) {
        if (this.remainingAttempts <= 0) {
            return DrawResult.YOU_LOST;
        }
        if (n < setting.getMin() || n > setting.getMax()) {
            throw new IllegalArgumentException("The number is outside boundaries");
        }
        remainingAttempts--;
        if (n > this.choice) {
            return DrawResult.YOURS_HIGH;
        }
        if (n < this.choice) {
            return DrawResult.YOURS_LOW;
        }
        return DrawResult.YOU_WON;
    }

}
