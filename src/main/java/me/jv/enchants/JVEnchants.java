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
import org.bukkit.entity.Animals;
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
        {"primeiro_golpe", "Primeiro Golpe", "Mais dano em alvos com a vida cheia"},
        {"revelar", "Revelar", "Faz o alvo brilhar"},
        {"banquete", "Banquete", "Recupera fome ao matar"},
        {"flecha_de_fraqueza", "Flecha de Fraqueza", "Enfraquece o alvo"},
        {"flecha_puxao", "Flecha Puxão", "Puxa o alvo na sua direção"},
        {"cabeca_dura", "Cabeça Dura", "Reduz o dano de projéteis"},
        {"imunidade", "Imunidade", "Chance de remover veneno e decomposição"},
        {"adrenalina", "Adrenalina", "Velocidade ao levar dano"},
        {"paraquedas", "Paraquedas", "Segure shift no ar para cair devagar"},
        {"nausea", "Náusea", "Chance de deixar o alvo tonto"},
        {"sombra", "Sombra", "Invisibilidade depois de matar"},
        {"furia", "Fúria", "Chance de ganhar força depois de matar"},
        {"matador_de_gigantes", "Matador de Gigantes", "Mais dano em alvos com muita vida"},
        {"golpe_em_area", "Golpe em Área", "Atinge também os monstros ao redor"},
        {"tesouro", "Tesouro", "Chance de monstros soltarem esmeralda"},
        {"frutifero", "Frutífero", "Chance de cair maçã ao cortar troncos"},
        {"garimpeiro", "Garimpeiro", "Chance rara de achar esmeralda na pedra"},
        {"lanterna", "Lanterna", "Enxerga no escuro enquanto segura a picareta"},
        {"arco_vampiro", "Arco Vampiro", "Recupera vida ao flechar monstros"},
        {"flecha_sombria", "Flecha Sombria", "Escurece a visão do alvo"},
        {"sortudo", "Sortudo", "Aumenta a sua sorte"},
        {"couraca", "Couraça", "Ganha corações extras de absorção"},
        {"escalador", "Escalador", "Sobe degraus mais altos sem pular"},
        {"coveiro", "Coveiro", "Chance rara de achar pepita de ouro cavando"},
        {"lancador", "Lançador", "Joga o alvo para o alto"},
        {"sede_de_sangue", "Sede de Sangue", "Velocidade depois de matar"},
        {"cacador", "Caçador", "Mais dano em animais"},
        {"escuridao", "Escuridão", "Chance de escurecer a visão do alvo"},
        {"atordoar", "Atordoar", "Chance de quase paralisar o alvo"},
        {"acougueiro", "Açougueiro", "Animais soltam mais itens"},
        {"flecha_levitante", "Flecha Levitante", "Faz o alvo flutuar"},
        {"flecha_raio", "Flecha Trovejante", "Chance de cair um raio no alvo"},
        {"flecha_teleporte", "Flecha Teleporte", "Chance de teleportar até onde a flecha bater (20% por nível)"},
        {"mergulhador", "Mergulhador", "Respira embaixo d'água"},
        {"espinhos_venenosos", "Espinhos Venenosos", "Chance de envenenar quem te atacar"},
        {"ultimo_suspiro", "Último Suspiro", "Cura e proteção quando a vida está baixa"},
        {"a_prova_de_fogo", "À Prova de Fogo", "Reduz dano de fogo e lava"},
        {"nadador", "Nadador", "Nada mais rápido"},
        {"pressa", "Pressa", "Minera mais rápido"},
        {"sangramento", "Sangramento", "Faz o alvo sofrer dano de decomposição"},
        {"cegueira", "Cegueira", "Chance de cegar o alvo"},
        {"fraqueza", "Fraqueza", "Enfraquece o alvo"},
        {"levitacao", "Levitação", "Chance de fazer o alvo flutuar"},
        {"decapitador", "Decapitador", "Chance de o mob soltar a cabeça"},
        {"duelista", "Duelista", "Mais dano contra jogadores"},
        {"berserker", "Berserker", "Mais dano quando sua vida está abaixo da metade"},
        {"flecha_congelante", "Flecha Congelante", "Deixa o alvo lento"},
        {"flecha_venenosa", "Flecha Venenosa", "Envenena o alvo"},
        {"sniper", "Sniper", "Mais dano quanto mais longe o alvo"},
        {"visao_noturna", "Visão Noturna", "Enxerga no escuro"},
        {"guardiao", "Guardião", "Reduz o dano recebido"},
        {"regeneracao", "Regeneração", "Recupera vida aos poucos"},
        {"ancora", "Âncora", "Reduz o empurrão que você leva"},
        {"minerador_sabio", "Minerador Sábio", "Mais XP ao minerar"},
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
        int sangra = nivel(arma, "sangramento");
        if (sangra > 0) efeito(alvo, PotionEffectType.WITHER, 40 + sangra * 10, 0);
        if (sorte(nivel(arma, "cegueira") * 0.08)) efeito(alvo, PotionEffectType.BLINDNESS, 60, 0);
        int fraco = nivel(arma, "fraqueza");
        if (fraco > 0) efeito(alvo, PotionEffectType.WEAKNESS, 40 + fraco * 20, 0);
        int voa = nivel(arma, "levitacao");
        if (sorte(voa * 0.05)) efeito(alvo, PotionEffectType.LEVITATION, 20 + voa * 6, 0);
        if (alvo instanceof Player) event.setDamage(event.getDamage() * (1 + nivel(arma, "duelista") * 0.05));
        AttributeInstance minha = p.getAttribute(Attribute.MAX_HEALTH);
        if (minha != null && p.getHealth() < minha.getValue() * 0.5) {
            event.setDamage(event.getDamage() * (1 + nivel(arma, "berserker") * 0.08));
        }
        int lanca = nivel(arma, "lancador");
        if (lanca > 0) getServer().getScheduler().runTask(this, () ->
            alvo.setVelocity(alvo.getVelocity().setY(0.3 + lanca * 0.1))); // depois do empurrão normal
        if (alvo instanceof Animals) event.setDamage(event.getDamage() * (1 + nivel(arma, "cacador") * 0.15));
        if (sorte(nivel(arma, "escuridao") * 0.1)) efeito(alvo, PotionEffectType.DARKNESS, 80, 0);
        if (sorte(nivel(arma, "atordoar") * 0.06)) efeito(alvo, PotionEffectType.SLOWNESS, 30, 5);
        if (sorte(nivel(arma, "nausea") * 0.1)) efeito(alvo, PotionEffectType.NAUSEA, 120, 0);
        AttributeInstance dele = alvo.getAttribute(Attribute.MAX_HEALTH);
        if (dele != null && dele.getValue() > 30) {
            event.setDamage(event.getDamage() * (1 + nivel(arma, "matador_de_gigantes") * 0.08));
        }
        int area = nivel(arma, "golpe_em_area");
        if (area > 0 && alvo instanceof Enemy) {
            for (var perto : alvo.getNearbyEntities(2.5, 1.5, 2.5)) {
                // sem autor no dano, para não disparar este evento de novo
                if (perto instanceof LivingEntity outro && perto instanceof Enemy) outro.damage(area);
            }
        }
        AttributeInstance cheia = alvo.getAttribute(Attribute.MAX_HEALTH);
        if (cheia != null && alvo.getHealth() >= cheia.getValue()) {
            event.setDamage(event.getDamage() * (1 + nivel(arma, "primeiro_golpe") * 0.1));
        }
        int revela = nivel(arma, "revelar");
        if (revela > 0) efeito(alvo, PotionEffectType.GLOWING, revela * 40, 0);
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

    private void efeito(LivingEntity alvo, PotionEffectType tipo, int ticks, int forca) {
        alvo.addPotionEffect(new PotionEffect(tipo, ticks, forca));
    }

    private int marca(Projectile flecha, String id) {
        return flecha.getPersistentDataContainer()
            .getOrDefault(new NamespacedKey(this, id), PersistentDataType.INTEGER, 0);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void aoFlechar(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Projectile flecha) || !(event.getEntity() instanceof LivingEntity alvo)) return;
        int gelo = marca(flecha, "flecha_congelante");
        if (gelo > 0) efeito(alvo, PotionEffectType.SLOWNESS, 30 + gelo * 15, gelo >= 4 ? 2 : 1);
        int veneno = marca(flecha, "flecha_venenosa");
        if (veneno > 0) efeito(alvo, PotionEffectType.POISON, 30 + veneno * 20, 0);
        int levita = marca(flecha, "flecha_levitante");
        if (levita > 0) efeito(alvo, PotionEffectType.LEVITATION, 10 + levita * 8, 0);
        if (sorte(marca(flecha, "flecha_raio") * 0.1)) {
            alvo.getWorld().strikeLightningEffect(alvo.getLocation());
            event.setDamage(event.getDamage() + 5);
        }
        int sombria = marca(flecha, "flecha_sombria");
        if (sombria > 0) efeito(alvo, PotionEffectType.DARKNESS, 40 + sombria * 15, 0);
        int sugar = marca(flecha, "arco_vampiro");
        if (sugar > 0 && alvo instanceof Enemy && flecha.getShooter() instanceof Player dono && !dono.isDead()) {
            dono.heal(sugar * 0.6);
        }
        int fraca = marca(flecha, "flecha_de_fraqueza");
        if (fraca > 0) efeito(alvo, PotionEffectType.WEAKNESS, 40 + fraca * 20, 0);
        int puxa = marca(flecha, "flecha_puxao");
        if (puxa > 0 && flecha.getShooter() instanceof Player quem && quem.getWorld().equals(alvo.getWorld())) {
            var rumo = quem.getLocation().toVector().subtract(alvo.getLocation().toVector());
            if (rumo.lengthSquared() > 1) {
                var forca = rumo.normalize().multiply(0.3 + puxa * 0.2).setY(0.35);
                getServer().getScheduler().runTask(this, () -> alvo.setVelocity(forca));
            }
        }
        int sniper = marca(flecha, "sniper");
        if (sniper > 0 && flecha.getShooter() instanceof Player p && p.getWorld().equals(alvo.getWorld())) {
            double longe = Math.min(p.getLocation().distance(alvo.getLocation()) / 20.0, 2.0);
            event.setDamage(event.getDamage() * (1 + sniper * 0.08 * longe));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void aoApanhar(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player p)) return;
        int n = nivel(p.getInventory().getChestplate(), "guardiao");
        if (n > 0) event.setDamage(event.getDamage() * (1 - n * 0.03));
    }

    @EventHandler(ignoreCancelled = true)
    public void aoMinerarXp(BlockBreakEvent event) {
        int n = nivel(event.getPlayer().getInventory().getItemInMainHand(), "minerador_sabio");
        if (n > 0 && event.getExpToDrop() > 0) {
            event.setExpToDrop((int) Math.round(event.getExpToDrop() * (1 + n * 0.3)));
        }
    }

    @EventHandler
    public void aoDecapitar(EntityDeathEvent event) {
        Player p = event.getEntity().getKiller();
        if (p == null) return;
        Material cabeca = switch (event.getEntity().getType()) {
            case ZOMBIE -> Material.ZOMBIE_HEAD;
            case SKELETON -> Material.SKELETON_SKULL;
            case CREEPER -> Material.CREEPER_HEAD;
            case PIGLIN -> Material.PIGLIN_HEAD;
            default -> null;
        };
        if (cabeca != null && sorte(nivel(p.getInventory().getItemInMainHand(), "decapitador") * 0.04)) {
            event.getDrops().add(new ItemStack(cabeca));
        }
    }

    private final Map<UUID, Long> suspiros = new HashMap<>();

    @EventHandler(ignoreCancelled = true)
    public void aoTeleportar(ProjectileHitEvent event) {
        Projectile flecha = event.getEntity();
        NamespacedKey key = new NamespacedKey(this, "flecha_teleporte");
        int n = marca(flecha, "flecha_teleporte");
        if (n == 0) return;
        flecha.getPersistentDataContainer().remove(key);
        if (flecha.getShooter() instanceof Player p && p.isOnline() && !p.isDead()
                && p.getWorld().equals(flecha.getWorld()) && sorte(n * 0.2)) {
            var destino = flecha.getLocation();
            destino.setYaw(p.getLocation().getYaw());
            destino.setPitch(p.getLocation().getPitch());
            p.teleport(destino);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void aoDefender(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player p)) return;
        var causa = event.getCause();
        if (causa == EntityDamageEvent.DamageCause.FIRE || causa == EntityDamageEvent.DamageCause.FIRE_TICK
                || causa == EntityDamageEvent.DamageCause.LAVA || causa == EntityDamageEvent.DamageCause.HOT_FLOOR) {
            int fogo = nivel(p.getInventory().getLeggings(), "a_prova_de_fogo");
            if (fogo > 0) event.setDamage(event.getDamage() * (1 - fogo * 0.15));
        }
        if (event instanceof EntityDamageByEntityEvent ataque && ataque.getDamager() instanceof LivingEntity agressor) {
            int espinho = nivel(p.getInventory().getChestplate(), "espinhos_venenosos");
            if (sorte(espinho * 0.12)) efeito(agressor, PotionEffectType.POISON, 40 + espinho * 20, 0);
        }
        int folego = nivel(p.getInventory().getChestplate(), "ultimo_suspiro");
        AttributeInstance vida = p.getAttribute(Attribute.MAX_HEALTH);
        long agora = System.currentTimeMillis();
        if (folego > 0 && vida != null && p.getHealth() - event.getFinalDamage() < vida.getValue() * 0.3
                && agora - suspiros.getOrDefault(p.getUniqueId(), 0L) > 60_000) { // 1 vez por minuto
            suspiros.put(p.getUniqueId(), agora);
            efeito(p, PotionEffectType.REGENERATION, 40 + folego * 20, 1);
            efeito(p, PotionEffectType.RESISTANCE, 40 + folego * 20, 0);
        }
    }

    @EventHandler
    public void aoCacar(EntityDeathEvent event) {
        Player p = event.getEntity().getKiller();
        if (p == null) return;
        ItemStack arma = p.getInventory().getItemInMainHand();
        int sede = nivel(arma, "sede_de_sangue");
        if (sede > 0) efeito(p, PotionEffectType.SPEED, 40 + sede * 20, sede >= 4 ? 1 : 0);
        int acougue = nivel(arma, "acougueiro");
        if (acougue > 0 && event.getEntity() instanceof Animals) {
            for (ItemStack drop : event.getDrops()) {
                // só carne, couro e penas, para não duplicar sela ou armadura
                String tipo = drop.getType().name();
                boolean natural = tipo.endsWith("BEEF") || tipo.endsWith("PORKCHOP") || tipo.endsWith("CHICKEN")
                    || tipo.endsWith("MUTTON") || tipo.endsWith("RABBIT") || tipo.equals("LEATHER") || tipo.equals("FEATHER");
                if (natural && sorte(acougue * 0.2)) drop.setAmount(drop.getAmount() + 1);
            }
        }
    }

    @EventHandler
    public void aoVencer(EntityDeathEvent event) {
        Player p = event.getEntity().getKiller();
        if (p == null) return;
        ItemStack arma = p.getInventory().getItemInMainHand();
        int sombra = nivel(arma, "sombra");
        if (sombra > 0) efeito(p, PotionEffectType.INVISIBILITY, 20 + sombra * 20, 0);
        if (sorte(nivel(arma, "furia") * 0.15)) efeito(p, PotionEffectType.STRENGTH, 100, 0);
        if (event.getEntity() instanceof Enemy && sorte(nivel(arma, "tesouro") * 0.03)) {
            event.getDrops().add(new ItemStack(Material.EMERALD));
        }
    }

    // Achados ao quebrar blocos
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void aoAchar(BlockBreakEvent event) {
        Player p = event.getPlayer();
        if (p.getGameMode() == GameMode.CREATIVE) return;
        ItemStack tool = p.getInventory().getItemInMainHand();
        Material tipo = event.getBlock().getType();
        Material premio = null;
        if (Tag.LOGS.isTagged(tipo) && sorte(nivel(tool, "frutifero") * 0.03)) premio = Material.APPLE;
        if ((tipo == Material.STONE || tipo == Material.DEEPSLATE) && sorte(nivel(tool, "garimpeiro") * 0.004)) {
            premio = Material.EMERALD;
        }
        if (Tag.MINEABLE_SHOVEL.isTagged(tipo) && sorte(nivel(tool, "coveiro") * 0.005)) premio = Material.GOLD_NUGGET;
        if (premio != null) {
            event.getBlock().getWorld().dropItemNaturally(event.getBlock().getLocation(), new ItemStack(premio));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void aoResistir(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player p)) return;
        if (event.getCause() == EntityDamageEvent.DamageCause.PROJECTILE) {
            int dura = nivel(p.getInventory().getHelmet(), "cabeca_dura");
            if (dura > 0) event.setDamage(event.getDamage() * (1 - dura * 0.08));
        }
        int corre = nivel(p.getInventory().getLeggings(), "adrenalina");
        if (corre > 0) efeito(p, PotionEffectType.SPEED, 20 + corre * 15, corre >= 4 ? 1 : 0);
    }

    @EventHandler
    public void aoBanquetear(EntityDeathEvent event) {
        Player p = event.getEntity().getKiller();
        if (p == null) return;
        int n = nivel(p.getInventory().getItemInMainHand(), "banquete");
        if (n > 0) p.setFoodLevel(Math.min(20, p.getFoodLevel() + n));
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
        for (String id : new String[] {"explosivo", "rastreador", "flecha_congelante", "flecha_venenosa", "sniper",
            "flecha_levitante", "flecha_raio", "flecha_teleporte",
            "arco_vampiro", "flecha_sombria",
            "flecha_de_fraqueza", "flecha_puxao"}) {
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

            atributo(p, Attribute.KNOCKBACK_RESISTANCE, "ancora", nivel(inv.getBoots(), "ancora") * 0.2,
                AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.FEET);
            if (nivel(inv.getHelmet(), "visao_noturna") > 0) efeito(p, PotionEffectType.NIGHT_VISION, 300, 0);
            int regen = nivel(inv.getLeggings(), "regeneracao");
            if (regen > 0 && !p.isDead() && ciclo % (2 * (12 - regen * 2)) == 0) p.heal(1);

            if (nivel(inv.getHelmet(), "mergulhador") > 0) efeito(p, PotionEffectType.WATER_BREATHING, 40, 0);
            int nado = nivel(inv.getBoots(), "nadador");
            if (nado > 0 && p.isInWater()) efeito(p, PotionEffectType.DOLPHINS_GRACE, 30, (nado - 1) / 2);
            int pressa = nivel(inv.getItemInMainHand(), "pressa");
            if (pressa > 0) efeito(p, PotionEffectType.HASTE, 30, (pressa - 1) / 2);

            atributo(p, Attribute.STEP_HEIGHT, "escalador", nivel(inv.getBoots(), "escalador") * 0.1,
                AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.FEET);
            if (nivel(inv.getItemInMainHand(), "lanterna") > 0) efeito(p, PotionEffectType.NIGHT_VISION, 300, 0);
            int sortudo = nivel(inv.getHelmet(), "sortudo");
            if (sortudo > 0) efeito(p, PotionEffectType.LUCK, 40, sortudo - 1);
            int couraca = nivel(inv.getChestplate(), "couraca");
            if (couraca > 0 && ciclo % 60 == 0) efeito(p, PotionEffectType.ABSORPTION, 620, (couraca - 1) / 2);

            if (sorte(nivel(inv.getChestplate(), "imunidade") * 0.1)) {
                p.removePotionEffect(PotionEffectType.POISON);
                p.removePotionEffect(PotionEffectType.WITHER);
            }
            if (p.isSneaking() && p.getFallDistance() > 2 && nivel(inv.getBoots(), "paraquedas") > 0) {
                efeito(p, PotionEffectType.SLOW_FALLING, 30, 0);
            }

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
