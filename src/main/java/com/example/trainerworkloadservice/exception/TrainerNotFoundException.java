package com.example.trainerworkloadservice.exception;

public class TrainerNotFoundException extends RuntimeException {

    public TrainerNotFoundException(String trainerUsername) {
        super("Trainer not found: " + trainerUsername);
    }
}
