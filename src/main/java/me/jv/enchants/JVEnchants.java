package me.jv.enchants;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Projectile;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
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
        getServer().getScheduler().runTaskTimer(this, this::atualizar, 20L, 10L);
    }

    private int nivel(ItemStack item, String id) {
        if (item == null || item.isEmpty()) return 0;
        Enchantment e = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT)
            .getOrThrow(RegistryKey.ENCHANTMENT.typedKey(Key.key("jv", id)));
        return item.getEnchantmentLevel(e);
    }

    private boolean sorte(double chance) {
        return ThreadLocalRandom.current().nextDouble() < chance;
    }

    private static final String[][] DESCRICOES = {
        {"lenhador", "Lenhador", "Derruba a árvore inteira"},
        {"minerador_de_veios", "Minerador de Veios", "Quebra o veio de minério inteiro"},
        {"fundicao", "Fundição", "Ferro, ouro e cobre já saem em barra (20% por nível)"},
        {"britadeira", "Britadeira", "Quebra 3x3; cada nível aumenta a profundidade"},
        {"vampirismo", "Vampirismo", "Recupera vida ao acertar monstros"},
        {"ima", "Ímã", "Puxa itens e manda os drops para o inventário"},
        {"veneno", "Veneno", "Envenena o alvo"},
        {"congelamento", "Congelamento", "Deixa o alvo lento"},
        {"trovao", "Trovão", "Chance de cair um raio no alvo"},
        {"sabedoria", "Sabedoria", "Mais XP ao matar mobs"},
        {"executor", "Executor", "Mais dano em alvos com pouca vida"},
        {"explosivo", "Flecha Explosiva", "A flecha explode sem quebrar blocos"},
        {"rastreador", "Rastreador", "O alvo atingido fica brilhando"},
        {"agricultor", "Agricultor", "Replanta e pode dar colheita extra"},
        {"escavadora", "Escavadora", "Quebra blocos conectados de terra, areia e cascalho"},
        {"saciedade", "Saciedade", "Recupera a fome aos poucos"},
        {"vitalidade", "Vitalidade", "Dá um coração extra por nível"},
        {"armadura_flamejante", "Armadura Flamejante", "Chance de incendiar quem te atacar"},
        {"velocista", "Velocista", "Você corre mais rápido"},
        {"super_salto", "Super Salto", "Você pula mais alto"},
        {"amortecimento", "Amortecimento", "Reduz o dano de queda"},
    };

    // Escreve a descrição dos encantamentos no item (aparece ao passar o mouse no inventário)
    private void atualizarDescricao(Player p, int slot) {
        ItemStack item = p.getInventory().getItem(slot);
        if (item == null || item.isEmpty() || !item.hasItemMeta() && item.getEnchantments().isEmpty()) return;
        ItemMeta meta = item.getItemMeta();

        List<Component> linhas = new ArrayList<>();
        StringBuilder assinatura = new StringBuilder();
        for (String[] d : DESCRICOES) {
            int n = nivel(item, d[0]);
            if (n == 0 && meta instanceof EnchantmentStorageMeta livro) { // livros encantados
                n = livro.getStoredEnchantLevel(RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT)
                    .getOrThrow(RegistryKey.ENCHANTMENT.typedKey(Key.key("jv", d[0]))));
            }
            if (n == 0) continue;
            assinatura.append(d[0]).append(';');
            linhas.add(Component.text(d[1] + ": " + d[2], NamedTextColor.DARK_AQUA)
                .decoration(TextDecoration.ITALIC, false));
        }

        NamespacedKey marca = new NamespacedKey(this, "descricao");
        String antiga = meta.getPersistentDataContainer().get(marca, PersistentDataType.STRING);
        String nova = assinatura.toString();
        if (antiga == null && (nova.isEmpty() || meta.hasLore())) return; // não apaga descrição de outros plugins
        if (nova.equals(antiga)) return;

        if (nova.isEmpty()) {
            meta.lore(null);
            meta.getPersistentDataContainer().remove(marca);
        } else {
            meta.lore(linhas);
            meta.getPersistentDataContainer().set(marca, PersistentDataType.STRING, nova);
        }
        item.setItemMeta(meta);
        p.getInventory().setItem(slot, item);
    }

    // Lenhador e Minerador de Veios
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void aoQuebrar(BlockBreakEvent event) {
        Player p = event.getPlayer();
        if (p.getGameMode() == GameMode.CREATIVE || p.isSneaking() || quebrando.contains(p.getUniqueId())) return;
        ItemStack tool = p.getInventory().getItemInMainHand();
        Block origem = event.getBlock();
        Material tipo = origem.getType();

        int lenhador = nivel(tool, "lenhador");
        int veios = nivel(tool, "minerador_de_veios");
        int pa = nivel(tool, "escavadora");

        // Agricultor: replanta a plantação madura
        if (nivel(tool, "agricultor") > 0 && Tag.CROPS.isTagged(tipo)
                && origem.getBlockData() instanceof Ageable a && a.getAge() == a.getMaximumAge()) {
            getServer().getScheduler().runTask(this, () -> {
                if (origem.getType().isAir() && origem.getRelative(0, -1, 0).getType() == Material.FARMLAND) origem.setType(tipo);
            });
            return;
        }

        boolean arvore = Tag.LOGS.isTagged(tipo) && lenhador > 0;
        boolean veio = (tipo.name().endsWith("_ORE") || tipo == Material.ANCIENT_DEBRIS) && veios > 0;
        boolean terra = Tag.MINEABLE_SHOVEL.isTagged(tipo) && pa > 0;
        int britadeira = nivel(tool, "britadeira");
        boolean area = !arvore && !veio && !terra && britadeira > 0 && Tag.MINEABLE_PICKAXE.isTagged(tipo);
        if (!arvore && !veio && !terra && !area) return;

        List<Block> blocos = area ? quadrado(p, origem, britadeira) : conectados(origem, tipo,
            arvore ? new int[] {16, 32, 64, 96, 128}[Math.min(lenhador, 5) - 1]
            : veio ? new int[] {8, 16, 32, 48, 64}[Math.min(veios, 5) - 1]
            : pa * 5);
        String id = area ? "britadeira" : arvore ? "lenhador" : veio ? "minerador_de_veios" : "escavadora";
        // Quebra no próximo tick, depois que o bloco original já foi quebrado
        getServer().getScheduler().runTask(this, () -> {
            quebrando.add(p.getUniqueId());
            try {
                for (Block b : blocos) {
                    ItemStack atual = p.getInventory().getItemInMainHand();
                    boolean aindaTem = nivel(atual, id) > 0;
                    if (!p.isOnline() || !aindaTem) break;
                    if (area ? Tag.MINEABLE_PICKAXE.isTagged(b.getType()) && b.isPreferredTool(atual) : b.getType() == tipo) p.breakBlock(b); // respeita proteções e gasta durabilidade
                }
            } finally {
                quebrando.remove(p.getUniqueId());
            }
        });
    }

    // Área 3x3 de frente para a face minerada; cada nível soma uma camada de profundidade
    private List<Block> quadrado(Player p, Block origem, int profundidade) {
        var face = p.getTargetBlockFace(6);
        if (face == null) return List.of();
        List<Block> blocos = new ArrayList<>();
        for (int d = 0; d < profundidade; d++)
            for (int a = -1; a <= 1; a++)
                for (int b = -1; b <= 1; b++) {
                    int x = face.getModX() != 0 ? -face.getModX() * d : a;
                    int y = face.getModY() != 0 ? -face.getModY() * d : (face.getModX() != 0 ? a : b);
                    int z = face.getModZ() != 0 ? -face.getModZ() * d : (face.getModX() != 0 || face.getModY() != 0 ? b : 0);
                    Block alvo = origem.getRelative(x, y, z);
                    if (!alvo.equals(origem)) blocos.add(alvo);
                }
        return blocos;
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
        boolean fundir = sorte(nivel(tool, "fundicao") * 0.2); // 20% por nível
        boolean ima = nivel(tool, "ima") > 0;
        boolean colheita = event.getBlockState().getBlockData() instanceof Ageable a
            && a.getAge() == a.getMaximumAge() && sorte(nivel(tool, "agricultor") * 0.2);
        if (!fundir && !ima && !colheita) return;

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
            if (colheita) {
                stack = stack.clone();
                stack.setAmount(stack.getAmount() + 1);
                item.setItemStack(stack);
            }
            if (ima) {
                var sobra = p.getInventory().addItem(stack.clone());
                if (sobra.isEmpty()) it.remove();
                else item.setItemStack(sobra.values().iterator().next());
            }
        }
    }

    // Encantamentos de espada e armadura flamejante
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void aoAtacar(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player vitima && event.getDamager() instanceof LivingEntity agressor) {
            int fogo = nivel(vitima.getInventory().getChestplate(), "armadura_flamejante");
            if (sorte(fogo * 0.15)) agressor.setFireTicks(40 + fogo * 20);
        }
        if (!(event.getDamager() instanceof Player p) || !(event.getEntity() instanceof LivingEntity alvo)) return;
        if (event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK || p.getAttackCooldown() < 0.9f) return;
        ItemStack arma = p.getInventory().getItemInMainHand();

        int vampiro = nivel(arma, "vampirismo");
        if (vampiro > 0 && alvo instanceof Enemy) p.heal(vampiro * 0.6);
        int veneno = nivel(arma, "veneno");
        if (veneno > 0) alvo.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 30 + veneno * 20, veneno >= 4 ? 1 : 0));
        int gelo = nivel(arma, "congelamento");
        if (gelo > 0) alvo.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 20 + gelo * 15, gelo >= 4 ? 2 : 1));
        if (sorte(nivel(arma, "trovao") * 0.06)) {
            alvo.getWorld().strikeLightningEffect(alvo.getLocation());
            event.setDamage(event.getDamage() + 5);
        }
        AttributeInstance vida = alvo.getAttribute(Attribute.MAX_HEALTH);
        if (vida != null && alvo.getHealth() < vida.getValue() * 0.3) {
            event.setDamage(event.getDamage() * (1 + nivel(arma, "executor") * 0.15));
        }
    }

    @EventHandler
    public void aoMorrer(EntityDeathEvent event) {
        Player p = event.getEntity().getKiller();
        if (p == null || event.getEntity() instanceof Player) return;
        int n = nivel(p.getInventory().getItemInMainHand(), "sabedoria");
        if (n > 0) event.setDroppedExp((int) Math.round(event.getDroppedExp() * (1 + n * 0.3)));
    }

    // Arco
    @EventHandler(ignoreCancelled = true)
    public void aoAtirar(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        for (String id : new String[] {"explosivo", "rastreador"}) {
            int n = nivel(event.getBow(), id);
            if (n > 0) event.getProjectile().getPersistentDataContainer()
                .set(new NamespacedKey(this, id), PersistentDataType.INTEGER, n);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void aoAcertar(ProjectileHitEvent event) {
        Projectile flecha = event.getEntity();
        var dados = flecha.getPersistentDataContainer();
        NamespacedKey exp = new NamespacedKey(this, "explosivo");
        Integer forca = dados.get(exp, PersistentDataType.INTEGER);
        if (forca != null) {
            dados.remove(exp);
            // não quebra blocos nem coloca fogo
            flecha.getWorld().createExplosion(flecha.getLocation(), 0.6f + forca * 0.3f, false, false,
                flecha.getShooter() instanceof Player p ? p : null);
        }
        Integer marca = dados.get(new NamespacedKey(this, "rastreador"), PersistentDataType.INTEGER);
        if (marca != null && event.getHitEntity() instanceof LivingEntity alvo) {
            alvo.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, marca * 60, 0));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void aoCair(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player p) || event.getCause() != EntityDamageEvent.DamageCause.FALL) return;
        int n = nivel(p.getInventory().getBoots(), "amortecimento");
        if (n > 0) event.setDamage(event.getDamage() * Math.max(0, 1 - n * 0.18));
    }

    // Roda a cada meio segundo: armaduras e ímã
    private int ciclo = 0;

    private void atualizar() {
        ciclo++;
        for (Player p : getServer().getOnlinePlayers()) {
            var inv = p.getInventory();
            for (int slot = 0; slot < inv.getSize(); slot++) atualizarDescricao(p, slot);
            atributo(p, Attribute.MAX_HEALTH, "vitalidade", nivel(inv.getChestplate(), "vitalidade") * 2.0,
                AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.CHEST);
            atributo(p, Attribute.MOVEMENT_SPEED, "velocista", nivel(inv.getLeggings(), "velocista") * 0.07,
                AttributeModifier.Operation.ADD_SCALAR, EquipmentSlotGroup.LEGS);
            atributo(p, Attribute.JUMP_STRENGTH, "super_salto", nivel(inv.getBoots(), "super_salto") * 0.07,
                AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.FEET);

            int fome = nivel(inv.getHelmet(), "saciedade");
            if (fome > 0 && ciclo % (2 * (12 - fome * 2)) == 0 && p.getFoodLevel() < 20) p.setFoodLevel(p.getFoodLevel() + 1);

            int ima = nivel(inv.getItemInMainHand(), "ima");
            if (ima > 0 && !p.isSneaking() && p.getGameMode() != GameMode.SPECTATOR) {
                for (var e : p.getNearbyEntities(ima + 1, ima + 1, ima + 1)) {
                    // ignora itens jogados por jogadores
                    if (e instanceof Item item && item.getThrower() == null && item.getPickupDelay() <= 0) item.teleport(p.getLocation());
                }
            }
        }
    }

    private void atributo(Player p, Attribute tipo, String id, double valor,
                          AttributeModifier.Operation op, EquipmentSlotGroup slot) {
        AttributeInstance inst = p.getAttribute(tipo);
        if (inst == null) return;
        NamespacedKey key = new NamespacedKey(this, id);
        AttributeModifier atual = inst.getModifier(key);
        if (atual != null && atual.getAmount() == valor) return;
        if (atual != null) inst.removeModifier(key);
        if (valor > 0) inst.addTransientModifier(new AttributeModifier(key, valor, op, slot));
    }
}
