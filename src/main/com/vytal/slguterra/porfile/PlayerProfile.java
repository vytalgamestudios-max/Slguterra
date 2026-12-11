package com.vytal.slugterra.profile;
import java.util.UUID;
public record PlayerProfile(UUID uuid, String name, int level, long experience, int slugCount) {}
