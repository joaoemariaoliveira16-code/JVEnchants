package me.jv.enchants;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import io.papermc.paper.registry.event.RegistryEvents;
import io.papermc.paper.registry.keys.EnchantmentKeys;
import io.papermc.paper.registry.keys.tags.EnchantmentTagKeys;
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemType;

import java.util.HashSet;
import java.util.Set;

public final class Bootstrap implements PluginBootstrap {

    private record Def(String id, String nome, TagKey<ItemType> itens, EquipmentSlotGroup slot) {
        TypedKey<Enchantment> key() {
            return EnchantmentKeys.create(Key.key("jv", id));
        }
    }

    private static Def mao(String id, String nome, TagKey<ItemType> itens) {
        return new Def(id, nome, itens, EquipmentSlotGroup.MAINHAND);
    }

    @Override
    public void bootstrap(BootstrapContext context) {
        Def[] defs = {
            mao("primeiro_golpe", "Primeiro Golpe", ItemTypeTagKeys.SWORDS),
            mao("revelar", "Revelar", ItemTypeTagKeys.SWORDS),
            mao("banquete", "Banquete", ItemTypeTagKeys.SWORDS),
            mao("flecha_de_fraqueza", "Flecha de Fraqueza", ItemTypeTagKeys.ENCHANTABLE_BOW),
            mao("flecha_puxao", "Flecha Puxão", ItemTypeTagKeys.ENCHANTABLE_BOW),
            new Def("cabeca_dura", "Cabeça Dura", ItemTypeTagKeys.ENCHANTABLE_HEAD_ARMOR, EquipmentSlotGroup.HEAD),
            new Def("imunidade", "Imunidade", ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR, EquipmentSlotGroup.CHEST),
            new Def("adrenalina", "Adrenalina", ItemTypeTagKeys.ENCHANTABLE_LEG_ARMOR, EquipmentSlotGroup.LEGS),
            new Def("paraquedas", "Paraquedas", ItemTypeTagKeys.ENCHANTABLE_FOOT_ARMOR, EquipmentSlotGroup.FEET),
            mao("nausea", "Náusea", ItemTypeTagKeys.SWORDS),
            mao("sombra", "Sombra", ItemTypeTagKeys.SWORDS),
            mao("furia", "Fúria", ItemTypeTagKeys.SWORDS),
            mao("matador_de_gigantes", "Matador de Gigantes", ItemTypeTagKeys.SWORDS),
            mao("golpe_em_area", "Golpe em Área", ItemTypeTagKeys.SWORDS),
            mao("tesouro", "Tesouro", ItemTypeTagKeys.SWORDS),
            mao("frutifero", "Frutífero", ItemTypeTagKeys.AXES),
            mao("garimpeiro", "Garimpeiro", ItemTypeTagKeys.PICKAXES),
            mao("lanterna", "Lanterna", ItemTypeTagKeys.PICKAXES),
            mao("arco_vampiro", "Arco Vampiro", ItemTypeTagKeys.ENCHANTABLE_BOW),
            mao("flecha_sombria", "Flecha Sombria", ItemTypeTagKeys.ENCHANTABLE_BOW),
            new Def("sortudo", "Sortudo", ItemTypeTagKeys.ENCHANTABLE_HEAD_ARMOR, EquipmentSlotGroup.HEAD),
            new Def("couraca", "Couraça", ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR, EquipmentSlotGroup.CHEST),
            new Def("escalador", "Escalador", ItemTypeTagKeys.ENCHANTABLE_FOOT_ARMOR, EquipmentSlotGroup.FEET),
            mao("coveiro", "Coveiro", ItemTypeTagKeys.SHOVELS),
            mao("lancador", "Lançador", ItemTypeTagKeys.SWORDS),
            mao("sede_de_sangue", "Sede de Sangue", ItemTypeTagKeys.SWORDS),
            mao("cacador", "Caçador", ItemTypeTagKeys.SWORDS),
            mao("escuridao", "Escuridão", ItemTypeTagKeys.SWORDS),
            mao("atordoar", "Atordoar", ItemTypeTagKeys.AXES),
            mao("acougueiro", "Açougueiro", ItemTypeTagKeys.AXES),
            mao("flecha_levitante", "Flecha Levitante", ItemTypeTagKeys.ENCHANTABLE_BOW),
            mao("flecha_raio", "Flecha Trovejante", ItemTypeTagKeys.ENCHANTABLE_BOW),
            mao("flecha_teleporte", "Flecha Teleporte", ItemTypeTagKeys.ENCHANTABLE_BOW),
            new Def("mergulhador", "Mergulhador", ItemTypeTagKeys.ENCHANTABLE_HEAD_ARMOR, EquipmentSlotGroup.HEAD),
            new Def("espinhos_venenosos", "Espinhos Venenosos", ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR, EquipmentSlotGroup.CHEST),
            new Def("ultimo_suspiro", "Último Suspiro", ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR, EquipmentSlotGroup.CHEST),
            new Def("a_prova_de_fogo", "À Prova de Fogo", ItemTypeTagKeys.ENCHANTABLE_LEG_ARMOR, EquipmentSlotGroup.LEGS),
            new Def("nadador", "Nadador", ItemTypeTagKeys.ENCHANTABLE_FOOT_ARMOR, EquipmentSlotGroup.FEET),
            mao("pressa", "Pressa", ItemTypeTagKeys.PICKAXES),
            mao("sangramento", "Sangramento", ItemTypeTagKeys.SWORDS),
            mao("cegueira", "Cegueira", ItemTypeTagKeys.SWORDS),
            mao("fraqueza", "Fraqueza", ItemTypeTagKeys.SWORDS),
            mao("levitacao", "Levitação", ItemTypeTagKeys.SWORDS),
            mao("decapitador", "Decapitador", ItemTypeTagKeys.SWORDS),
            mao("duelista", "Duelista", ItemTypeTagKeys.SWORDS),
            mao("berserker", "Berserker", ItemTypeTagKeys.SWORDS),
            mao("flecha_congelante", "Flecha Congelante", ItemTypeTagKeys.ENCHANTABLE_BOW),
            mao("flecha_venenosa", "Flecha Venenosa", ItemTypeTagKeys.ENCHANTABLE_BOW),
            mao("sniper", "Sniper", ItemTypeTagKeys.ENCHANTABLE_BOW),
            mao("minerador_sabio", "Minerador Sábio", ItemTypeTagKeys.PICKAXES),
            new Def("visao_noturna", "Visão Noturna", ItemTypeTagKeys.ENCHANTABLE_HEAD_ARMOR, EquipmentSlotGroup.HEAD),
            new Def("guardiao", "Guardião", ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR, EquipmentSlotGroup.CHEST),
            new Def("regeneracao", "Regeneração", ItemTypeTagKeys.ENCHANTABLE_LEG_ARMOR, EquipmentSlotGroup.LEGS),
            new Def("ancora", "Âncora", ItemTypeTagKeys.ENCHANTABLE_FOOT_ARMOR, EquipmentSlotGroup.FEET),
            mao("lenhador", "Lenhador", ItemTypeTagKeys.AXES),
            mao("minerador_de_veios", "Minerador de Veios", ItemTypeTagKeys.PICKAXES),
            mao("fundicao", "Fundição", ItemTypeTagKeys.PICKAXES),
            mao("britadeira", "Britadeira", ItemTypeTagKeys.PICKAXES),
            mao("vampirismo", "Vampirismo", ItemTypeTagKeys.SWORDS),
            mao("ima", "Ímã", ItemTypeTagKeys.ENCHANTABLE_MINING),
            mao("veneno", "Veneno", ItemTypeTagKeys.SWORDS),
            mao("congelamento", "Congelamento", ItemTypeTagKeys.SWORDS),
            mao("trovao", "Trovão", ItemTypeTagKeys.SWORDS),
            mao("sabedoria", "Sabedoria", ItemTypeTagKeys.SWORDS),
            mao("executor", "Executor", ItemTypeTagKeys.SWORDS),
            mao("explosivo", "Flecha Explosiva", ItemTypeTagKeys.ENCHANTABLE_BOW),
            mao("rastreador", "Rastreador", ItemTypeTagKeys.ENCHANTABLE_BOW),
            mao("agricultor", "Agricultor", ItemTypeTagKeys.HOES),
            mao("escavadora", "Escavadora", ItemTypeTagKeys.SHOVELS),
            new Def("saciedade", "Saciedade", ItemTypeTagKeys.ENCHANTABLE_HEAD_ARMOR, EquipmentSlotGroup.HEAD),
            new Def("vitalidade", "Vitalidade", ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR, EquipmentSlotGroup.CHEST),
            new Def("armadura_flamejante", "Armadura Flamejante", ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR, EquipmentSlotGroup.CHEST),
            new Def("velocista", "Velocista", ItemTypeTagKeys.ENCHANTABLE_LEG_ARMOR, EquipmentSlotGroup.LEGS),
            new Def("super_salto", "Super Salto", ItemTypeTagKeys.ENCHANTABLE_FOOT_ARMOR, EquipmentSlotGroup.FEET),
            new Def("amortecimento", "Amortecimento", ItemTypeTagKeys.ENCHANTABLE_FOOT_ARMOR, EquipmentSlotGroup.FEET),
        };

        context.getLifecycleManager().registerEventHandler(RegistryEvents.ENCHANTMENT.compose(), event -> {
            for (Def d : defs) {
                event.registry().register(d.key(), b -> b
                    .description(Component.text(d.nome()))
                    .supportedItems(event.getOrCreateTag(d.itens()))
                    .maxLevel(5)
                    .weight(3)
                    .anvilCost(2)
                    .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(1, 7))
                    .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(50, 7))
                    .activeSlots(d.slot()));
            }
        });

        context.getLifecycleManager().registerEventHandler(LifecycleEvents.TAGS.postFlatten(RegistryKey.ENCHANTMENT), event -> {
            Set<TypedKey<Enchantment>> todos = new HashSet<>();
            for (Def d : defs) todos.add(d.key());
            event.registrar().addToTag(EnchantmentTagKeys.IN_ENCHANTING_TABLE, todos);
        });
    }
}
