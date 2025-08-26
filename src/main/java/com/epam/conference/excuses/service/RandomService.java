package com.epam.conference.excuses.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class RandomService {

    public double nextDouble() {
        return ThreadLocalRandom.current().nextDouble();
    }

    public double nextDouble(double min, double max) {
        return ThreadLocalRandom.current().nextDouble(min, max);
    }

    public int nextInt(int bound) {
        return ThreadLocalRandom.current().nextInt(bound);
    }

    public int nextInt(int min, int max) {
        return ThreadLocalRandom.current().nextInt(min, max);
    }

    public <T> T getRandomElement(List<T> list) {
        if (list == null || list.isEmpty()) {
            throw new IllegalArgumentException("List cannot be null or empty");
        }
        int index = nextInt(list.size());
        return list.get(index);
    }

    public <T> T getRandomElement(T[] array) {
        if (array == null || array.length == 0) {
            throw new IllegalArgumentException("Array cannot be null or empty");
        }
        int index = nextInt(array.length);
        return array[index];
    }

    public boolean shouldTrigger(double probability) {
        if (probability < 0.0 || probability > 1.0) {
            throw new IllegalArgumentException("Probability must be between 0.0 and 1.0");
        }
        return nextDouble() < probability;
    }
}