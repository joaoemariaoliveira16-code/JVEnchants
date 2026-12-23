package me.jv.enchants;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public final class JVEnchants extends JavaPlugin implements Listener {

    private final Set<UUID> quebrando = new HashSet<>();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    private int nivel(ItemStack item, TypedKey<Enchantment> key) {
        if (item.isEmpty()) return 0;
        Enchantment e = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT).getOrThrow(key);
        return item.getEnchantmentLevel(e);
    }

    // Lenhador e Minerador de Veios
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void aoQuebrar(BlockBreakEvent event) {
        Player p = event.getPlayer();
        if (p.getGameMode() == GameMode.CREATIVE || p.isSneaking() || quebrando.contains(p.getUniqueId())) return;
        ItemStack tool = p.getInventory().getItemInMainHand();
        Block origem = event.getBlock();
        Material tipo = origem.getType();

        boolean arvore = Tag.LOGS.isTagged(tipo) && nivel(tool, Keys.LENHADOR) > 0;
        boolean veio = (tipo.name().endsWith("_ORE") || tipo == Material.ANCIENT_DEBRIS) && nivel(tool, Keys.VEIOS) > 0;
        if (!arvore && !veio) return;

        List<Block> blocos = conectados(origem, tipo, arvore ? 128 : 64);
        // Quebra no próximo tick, depois que o bloco original já foi quebrado
        getServer().getScheduler().runTask(this, () -> {
            quebrando.add(p.getUniqueId());
            try {
                for (Block b : blocos) {
                    ItemStack atual = p.getInventory().getItemInMainHand();
                    boolean aindaTem = nivel(atual, arvore ? Keys.LENHADOR : Keys.VEIOS) > 0;
                    if (!p.isOnline() || !aindaTem) break;
                    if (b.getType() == tipo) p.breakBlock(b); // respeita proteções e gasta durabilidade
                }
            } finally {
                quebrando.remove(p.getUniqueId());
            }
        });
    }

    private List<Block> conectados(Block origem, Material tipo, int limite) {
        List<Block> achados = new ArrayList<>();
        Set<Block> vistos = new HashSet<>();
        Deque<Block> fila = new ArrayDeque<>();
        fila.add(origem);
        vistos.add(origem);
        while (!fila.isEmpty() && achados.size() < limite) {
            Block atual = fila.poll();
            for (int x = -1; x <= 1; x++)
                for (int y = -1; y <= 1; y++)
                    for (int z = -1; z <= 1; z++) {
                        Block v = atual.getRelative(x, y, z);
                        if (v.getType() == tipo && vistos.add(v) && achados.size() < limite) {
                            achados.add(v);
                            fila.add(v);
                        }
                    }
        }
        return achados;
    }

    // Fundição e Ímã
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void aoDropar(BlockDropItemEvent event) {
        Player p = event.getPlayer();
        ItemStack tool = p.getInventory().getItemInMainHand();
        boolean fundir = nivel(tool, Keys.FUNDICAO) > 0;
        boolean ima = nivel(tool, Keys.IMA) > 0;
        if (!fundir && !ima) return;

        Iterator<Item> it = event.getItems().iterator();
        while (it.hasNext()) {
            Item item = it.next();
            ItemStack stack = item.getItemStack();
            if (fundir) {
                Material novo = switch (stack.getType()) {
                    case RAW_IRON -> Material.IRON_INGOT;
                    case RAW_GOLD -> Material.GOLD_INGOT;
                    case RAW_COPPER -> Material.COPPER_INGOT;
                    case ANCIENT_DEBRIS -> Material.NETHERITE_SCRAP;
                    default -> null;
                };
                if (novo != null) {
                    stack = new ItemStack(novo, stack.getAmount());
                    item.setItemStack(stack);
                }
            }
            if (ima) {
                var sobra = p.getInventory().addItem(stack.clone());
                if (sobra.isEmpty()) it.remove();
                else item.setItemStack(sobra.values().iterator().next());
            }
        }
    }

    // Vampirismo: meio coração por nível
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void aoAtacar(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player p) || !(event.getEntity() instanceof Enemy)) return;
        if (event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK || p.getAttackCooldown() < 0.9f) return;
        int n = nivel(p.getInventory().getItemInMainHand(), Keys.VAMPIRISMO);
        if (n > 0) p.heal(n);
    }
}
