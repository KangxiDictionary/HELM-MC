package dev.helm.attack.mob;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

import dev.helm.follow.subject.EntityTypeNames;

public record MobSubject(List<Identifier> mobs) {

    public MobSubject {
        mobs = List.copyOf(mobs);
    }

    public boolean matches(Entity entity) {
        return entity != null && mobs.contains(EntityTypeNames.identifierOf(entity));
    }

    public String listed() {
        List<String> all = new ArrayList<>();
        for (Identifier mob : mobs) {
            all.add(mob.toString());
        }
        return String.join(", ", all);
    }

    public String describe() {
        return listed();
    }

    public String announce() {
        return "Attacking " + listed() + ".";
    }

    @Override
    public String toString() {
        return listed();
    }
}
