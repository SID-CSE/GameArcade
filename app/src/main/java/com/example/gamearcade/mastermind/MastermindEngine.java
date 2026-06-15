package com.example.gamearcade.mastermind;
import java.util.Random;

public class MastermindEngine {

    public static final int CODE_LEN = 4;

    public static final int NUM_COLORS = 6;

    public static final int MAX_ATTEMPTS = 10;

    private int[] secret;

    public MastermindEngine() {
        newGame();
    }

    public void newGame() {
        secret = generateSecret();
    }

    private int[] generateSecret() {
        Random rnd = new Random();
        int[] s = new int[CODE_LEN];
        for (int i = 0; i < CODE_LEN; i++) {
            s[i] = rnd.nextInt(NUM_COLORS);
        }
        return s;
    }

    public int[] evaluateGuess(int[] guess) {
        if (guess == null || guess.length != CODE_LEN) {
            return new int[]{0, 0};
        }

        int blacks = 0;
        // count frequencies excluding blacks
        int[] secretCount = new int[NUM_COLORS];
        int[] guessCount = new int[NUM_COLORS];

        for (int i = 0; i < CODE_LEN; i++) {
            if (secret[i] == guess[i]) {
                blacks++;
            } else {
                secretCount[secret[i]]++;
                guessCount[guess[i]]++;
            }
        }

        int whites = 0;
        for (int c = 0; c < NUM_COLORS; c++) {
            whites += Math.min(secretCount[c], guessCount[c]);
        }

        return new int[]{blacks, whites};
    }
    public int[] getSecret() {
        return secret.clone();
    }

    public boolean isWin(int[] guess) {
        int[] res = evaluateGuess(guess);
        return res[0] == CODE_LEN;
    }
}
