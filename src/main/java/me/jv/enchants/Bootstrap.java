package me.jv.enchants;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import io.papermc.paper.registry.event.RegistryEvents;
import io.papermc.paper.registry.keys.tags.EnchantmentTagKeys;
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.text.Component;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemType;

import java.util.Set;

public final class Bootstrap implements PluginBootstrap {

    private record Def(TypedKey<Enchantment> key, String nome, TagKey<ItemType> itens, int maxNivel, int peso) {}

    @Override
    public void bootstrap(BootstrapContext context) {
        var defs = new Def[] {
            new Def(Keys.LENHADOR, "Lenhador", ItemTypeTagKeys.AXES, 1, 3),
            new Def(Keys.VEIOS, "Minerador de Veios", ItemTypeTagKeys.PICKAXES, 1, 3),
            new Def(Keys.FUNDICAO, "Fundição", ItemTypeTagKeys.PICKAXES, 1, 3),
            new Def(Keys.VAMPIRISMO, "Vampirismo", ItemTypeTagKeys.SWORDS, 3, 3),
            new Def(Keys.IMA, "Ímã", ItemTypeTagKeys.ENCHANTABLE_MINING, 1, 5),
        };

        context.getLifecycleManager().registerEventHandler(RegistryEvents.compose(RegistryKey.ENCHANTMENT), event -> {
            for (Def d : defs) {
                event.registry().register(d.key(), b -> b
                    .description(Component.text(d.nome()))
                    .supportedItems(event.getOrCreateTag(d.itens()))
                    .maxLevel(d.maxNivel())
                    .weight(d.peso())
                    .anvilCost(2)
                    .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(10, 8))
                    .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(50, 8))
                    .activeSlots(EquipmentSlotGroup.MAINHAND));
            }
        });

        // Faz os encantamentos aparecerem na mesa de encantamento
        context.getLifecycleManager().registerEventHandler(LifecycleEvents.TAGS.postFlatten(RegistryKey.ENCHANTMENT), event ->
            event.registrar().addToTag(EnchantmentTagKeys.IN_ENCHANTING_TABLE,
                Set.of(Keys.LENHADOR, Keys.VEIOS, Keys.FUNDICAO, Keys.VAMPIRISMO, Keys.IMA)));
    }
}
