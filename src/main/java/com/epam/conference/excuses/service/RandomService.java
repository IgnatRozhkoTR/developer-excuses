package com.epam.conference.excuses.service;

import java.util.List;

public interface RandomService {
    double nextDouble();
    double nextDouble(double min, double max);
    int nextInt(int bound);
    int nextInt(int min, int max);
    <T> T getRandomElement(List<T> list);
    <T> T getRandomElement(T[] array);
    boolean shouldTrigger(double probability);
}