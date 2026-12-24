package com.dogfriends.serverevents;

import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

// De donde salen las armas y la municion que sueltan los eventos: DogArmas si esta, y si no
// QualityArmory. A DogArmas se le habla por reflexion para no necesitar su jar al compilar.
final class ArmasHook {

    private ArmasHook() {
    }

    private static Plugin activo(String nombre) {
        Plugin p = Bukkit.getPluginManager().getPlugin(nombre);
        return p != null && p.isEnabled() ? p : null;
    }

    static boolean disponible() {
        return activo("DogArmas") != null || activo("QualityArmory") != null;
    }

    static boolean itemExists(String name) throws ReflectiveOperationException {
        return activo("DogArmas") != null ? getItem(name) != null : QualityArmoryHook.itemExists(name);
    }

    // El objeto con ese id (ak47, 9mm, shell, chaleco_lince...), o null si no existe.
    static ItemStack getItem(String name) throws ReflectiveOperationException {
        Plugin armas = activo("DogArmas");
        if (armas == null) {
            return QualityArmoryHook.getItem(name);
        }
        Class<?> api = Class.forName("com.dogfriends.armas.Interfaz", true, armas.getClass().getClassLoader());
        return (ItemStack) api.getMethod("objeto", String.class).invoke(api.getMethod("obtener").invoke(null), name);
    }
}
