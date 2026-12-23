package me.jv.enchants;

import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.keys.EnchantmentKeys;
import net.kyori.adventure.key.Key;
import org.bukkit.enchantments.Enchantment;

final class Keys {
    static final TypedKey<Enchantment> LENHADOR = key("lenhador");
    static final TypedKey<Enchantment> VEIOS = key("minerador_de_veios");
    static final TypedKey<Enchantment> FUNDICAO = key("fundicao");
    static final TypedKey<Enchantment> VAMPIRISMO = key("vampirismo");
    static final TypedKey<Enchantment> IMA = key("ima");

    private static TypedKey<Enchantment> key(String name) {
        return EnchantmentKeys.create(Key.key("jv", name));
    }
}
