package me.hasenzahn1.pvp.utils;

import org.bukkit.damage.DamageSource;
import org.bukkit.entity.*;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

public class EventUtils {

    // FIX: Lava/Fire damage keep damaging the player as the damage is attributed to the player.
    // Now only one time actions are attributed like Falldamage, Void Damage or Elytra Damage.
    private static boolean isKillerAttributableCause(EntityDamageEvent.DamageCause cause) {
        return switch (cause) {
            case FALL, VOID, FLY_INTO_WALL, ENTITY_ATTACK, ENTITY_SWEEP_ATTACK, PROJECTILE, BLOCK_EXPLOSION, CONTACT -> true;
            default -> false;
        };
    }

    public static Entity getAttackingEntity(EntityDamageEvent event) {
        DamageSource source = event.getDamageSource();
        if(source.getCausingEntity() != null) return source.getCausingEntity();
        if(event.getEntity() instanceof Player && isKillerAttributableCause(event.getCause())) {
            return ((Player) event.getEntity()).getKiller();
        }
        return null;
    }

    public static Entity getAttackingEntity(EntityDeathEvent event) {
        DamageSource source = event.getDamageSource();
        if(source.getCausingEntity() != null) return source.getCausingEntity();
        if(event.getEntity() instanceof Player) return ((Player) event.getEntity()).getKiller();
        return null;
    }

    public static String getStringCauseFromEvent(EntityDamageEvent damageEvent) {
        if(damageEvent == null) return "#unknown";
        if(!(damageEvent.getEntity() instanceof Player)) return "#unknown";
        Player player = ((Player) damageEvent.getEntity());

        // Check player
        DamageSource source = damageEvent.getDamageSource();
        if(source.getCausingEntity() instanceof Player) return source.getCausingEntity().getUniqueId().toString();
        if(source.getCausingEntity() != null) return "#" + source.getCausingEntity().getType().name().toLowerCase();
        if(player.getKiller() != null) return player.getKiller().getUniqueId().toString();

        // no player involved return damage cause
        EntityDamageEvent.DamageCause cause = damageEvent.getCause();

        return switch (cause) {
            case LAVA -> "#lava";
            case FIRE, FIRE_TICK -> "#fire";
            case BLOCK_EXPLOSION, ENTITY_EXPLOSION -> {
                if (damageEvent instanceof EntityDamageByEntityEvent) {
                    Entity damagingEntity = ((EntityDamageByEntityEvent) damageEvent).getDamager();
                    if (damagingEntity instanceof TNTPrimed) {
                        yield "#tnt";
                    } else if (damagingEntity instanceof EnderCrystal) {
                        yield "#end_crystal";
                    } else if (damagingEntity instanceof Creeper) {
                        yield "#creeper";
                    }
                }
                yield "#explosion";
            }
            case FALL -> "#fall";
            case DROWNING -> "#drowning";
            case SUFFOCATION -> "#suffocation";
            case STARVATION -> "#starvation";
            case POISON -> "#poison";
            case MAGIC -> "#magic";
            case VOID -> "#void";
            case FALLING_BLOCK -> "#falling_block";
            case PROJECTILE -> "#projectile";
            case ENTITY_ATTACK, ENTITY_SWEEP_ATTACK -> {
                if (damageEvent instanceof EntityDamageByEntityEvent) {
                    Entity damagingEntity = ((EntityDamageByEntityEvent) damageEvent).getDamager();
                    yield "#" + damagingEntity.getType().name().toLowerCase();
                }
                yield "#entity";
            }
            case LIGHTNING -> "#lightning";
            case WITHER -> "#wither";
            case DRAGON_BREATH -> "#dragon_breath";
            case FLY_INTO_WALL -> "#kinetic";
            case HOT_FLOOR -> "#magma_block";
            case CRAMMING -> "#cramming";
            case DRYOUT -> "#dryout";
            case FREEZE -> "#freeze";
            case SONIC_BOOM -> "#sonic_boom";
            default -> "#" + cause.name().toLowerCase();
        };
    }

}
