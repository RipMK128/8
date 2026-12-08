package com.mythicpowers.power;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.object.ObjectContents;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Custom-textured "items" for every power and ability type: textured heads (orbs, cores,
 * crystals, black holes...) that work without any resource pack. They are used on the roll wheel,
 * in the menus, and inline in chat (/power list), which Minecraft 1.21.9+ can render.
 */
public final class Heads {

    private Heads() {}

    private static final Map<Power, String> POWERS = new EnumMap<>(Power.class);
    private static final Map<Archetype, String> ABILITIES = new EnumMap<>(Archetype.class);
    private static final Map<String, ItemStack> CACHE = new HashMap<>();

    public static final String PASSIVE = "e93e2068617872c542ecda1d27df4ece91c699907bf327c4ddb85309412d3939";
    public static final String CONTROLS = "5a5f29a76d1f91c165f63baac048670e7b1d37ce785a4d9c21d8c3a177b5";
    public static final String CODEX = "580557fe63f06b4c70e2c5eb2ef6c0d8d5b55fd09cc5de3bcb65f832e05d4c2e";
    public static final String BACK = "37aee9a75bf0df7897183015cca0b2a7d755c63388ff01752d5f4419fc645";
    public static final String CLOSE = "27548362a24c0fa8453e4d93e68c5969ddbde57bf6666c0319c1ed1e84d89065";
    public static final String ON = "4312ca4632def5ffaf2eb0d9d7cc7b55a50c4e3920d90372aab140781f5dfbc4";
    public static final String OFF = "beb588b21a6f98ad1ff4e085c552dcb050efc9cab427f46048f18fc803475f7";

    static {
        POWERS.put(Power.EREBUS, "6e451a4365c49b42d7cd4e08f6ed7be6612ee4d79ceee1c210b63d06c0514b9c");    // Black Hole
        POWERS.put(Power.STARFALL, "84859d0adfc93be19bb441e6edfd43f6bfe6912723033f963d009a11c4824510");  // Overflux Orb: a burning core in a void frame
        POWERS.put(Power.CIPHER, "edd624fb82a55d400202672b71a49f4abf858a6b01524cca247fad57ee1e30e2");    // Zero Gem
        POWERS.put(Power.SERAPH, "31bcda23d5c289b81ef3d34b3e7160708bd9597e308c47dfaf74d7fda95b8f41");    // Light Orb
        POWERS.put(Power.NIGHTFALL, "e81ead7a9f635e17c42d3adcfe1cc10edce5f0510adc75372dc61de32eed6447"); // Blood Moon
        POWERS.put(Power.WRAITH, "5879ed2b39fa0462c74292f5ca3d188420128b4a63ac75db8c97a094d1ac63f4");    // Shadow Orb
        POWERS.put(Power.UMBRA, "40715491bf2b85c276ffb7017bacb443c789b0e5d465fc33b5f993bd3b420fbd");     // Lunar Eclipse
        POWERS.put(Power.PANDORA, "8e51e65eb4052772382c9e507a54bded43e39f755b5ddf55b3f39443ced467f4");   // Pandora Sphere
        POWERS.put(Power.EMBER, "c3687e25c632bce8aa61e0d64c24e694c3eea629ea944f4cf30dcfb4fbce071");      // Fire Orb
        POWERS.put(Power.GLACIER, "ea62b9de6a26b86869ca22ea40f1bde80a0430a54547becce8fda8707777258f");   // Frost Dragon Core
        POWERS.put(Power.VAMPIRE, "e16de5e9241e8e56d12f14bb367e4adbfc2f279730aef37b747822f0ef69c77b");   // Crimson Orb
        POWERS.put(Power.TREMOR, "dbe2c1b8aee7db010659e7f467762c8df91602c4056e76efb3013b0012b5691");     // Basalt Orb
        POWERS.put(Power.ZEPHYR, "b9c3b20fe984c8dc494be3fc4d81ecfce9afadaddefa7628a5590709574f9367");    // Air Orb
        POWERS.put(Power.AEON, "eab8ead1dfa922ad875d1791259ebef9b55350e977156a5b46f504f5e435e631");      // Chronosphere
        POWERS.put(Power.GRAVITON, "3c0dae47a7675ba073d7ef55741f0fa5cce8b634e00ace65451c5576c27acc78");  // Dark Matter Core
        POWERS.put(Power.GEODE, "ec2ccd29b32d491eb1b183693a2f3565fcf62ef1277d86774c482b757765bf95");     // Amethyst Orb
        POWERS.put(Power.GRIMOIRE, "7ed5198ddcdd89be91c69fe9abfe2ca4c1947c7e2eac11f1846bd3122ca5b8c6");  // Magic Orb
        POWERS.put(Power.ASHBORN, "586b9bf923c8ffae1aab198dd91d1897262ec6b7195a0f4f055e9dc24f011062");   // Phoenix
        // the 1.16.0 powers (heads from the FreshCoal head database)
        POWERS.put(Power.ODINSON, "64dfd8d11659d18eed77706ac67de36423bf9a634ce39603afc94d306ae7");       // Viking
        POWERS.put(Power.TENGU, "734a526440fce278d999e1c3d88ef2e36f45c8293c311524189d353e68ebd7");       // Samurai Helmet (blue)

        ABILITIES.put(Archetype.BEAM, "83ed4ce23933e66e04df16070644f7599eeb55307f7eafe8d92f40fb3520863c");
        ABILITIES.put(Archetype.ORB, "a892fb3c45098ee39781c92b27a86ab3fe067a87479e2f1fb6547c099cf13071");
        ABILITIES.put(Archetype.NOVA, "182d72b56e6879b2bdf795224ddfd284c2253405d204f5bdc6df1065cbe3cdf9");
        ABILITIES.put(Archetype.DASH, "14b995d818a6f9acece98afa2a2f6eb225615e6a4e1e23f9bf9b6d1e0fd2d27");
        ABILITIES.put(Archetype.BLINK, "4ec1c3f7d09ce6c0cb48ed30b4596a5c14fae79def8bfd14a59fc1935600bc7b");
        ABILITIES.put(Archetype.SINGULARITY, "c4bd37827f3f55b838b64afe7f90c0d77eb400d50ddfea70ff35c29868fe8c45");
        ABILITIES.put(Archetype.RAIN, "559b83b93d4918cee103a1ed57bc2ced03b47547512c1f7ea181eff560b98032");
        ABILITIES.put(Archetype.CHAIN, "26f62e68a89f3d96dad4a6bbfd0d930a0a943c7378d4d3cb351a37812640b275");
        ABILITIES.put(Archetype.PRISON, "399c3bce75c59c6ec3a8e8265aed86980f4cda523e1922add6ceb5b9ef");
        ABILITIES.put(Archetype.ERUPTION, "cd4a7fce6f888e8042d634c7973b3cbc7e9320f1744608e6c5cdd5f4ef9ca393");
        ABILITIES.put(Archetype.AURA, "1d5a09884cb83ef5c908dddd385f246fefdee221712c010177f54376da238fdd");
        ABILITIES.put(Archetype.MARK, "ca64ac33eaeb690ac11d83d9ededec8a06674ef94f10d8d3bbacb9d55b5008bb");
        ABILITIES.put(Archetype.CATACLYSM, "13dd61e484263c34f1787f660cd600c28cc2fb0de65890274294acd2c3032068");
        ABILITIES.put(Archetype.WAVE, "24c22b8df0a853a49cb82e90a618d65012122361c8398062fcbaf74d5696c2a9");
        ABILITIES.put(Archetype.REWIND, "1b9add43e0e770b7c4ccdcf6708f8b9e875ff13b2a75ab63ff69f2f0e57af9e5");
        ABILITIES.put(Archetype.OBLIVION, "6e451a4365c49b42d7cd4e08f6ed7be6612ee4d79ceee1c210b63d06c0514b9c");
        ABILITIES.put(Archetype.JUDGEMENT, "13dd61e484263c34f1787f660cd600c28cc2fb0de65890274294acd2c3032068");
        // the 1.6.0 types reuse fitting orbs from above
        ABILITIES.put(Archetype.BOOMERANG, "b9c3b20fe984c8dc494be3fc4d81ecfce9afadaddefa7628a5590709574f9367"); // Air Orb
        ABILITIES.put(Archetype.TRAP, "4d9e8de1fe176083869e302524c65010d7cf2e31b063ebb8bc76b79d14130");        // Poison Bomb
        ABILITIES.put(Archetype.WALL, "dbe2c1b8aee7db010659e7f467762c8df91602c4056e76efb3013b0012b5691");       // Basalt Orb
        ABILITIES.put(Archetype.TETHER, "e16de5e9241e8e56d12f14bb367e4adbfc2f279730aef37b747822f0ef69c77b");    // Crimson Orb
        ABILITIES.put(Archetype.TOTEM, "3bdcd6a074d570dbb343ec4adef1212a5cc549dd7b4901bd662aa63311d3a83f");     // Spirit Orb
        ABILITIES.put(Archetype.LEAP, "586b9bf923c8ffae1aab198dd91d1897262ec6b7195a0f4f055e9dc24f011062");      // Phoenix
        ABILITIES.put(Archetype.RAY, "31bcda23d5c289b81ef3d34b3e7160708bd9597e308c47dfaf74d7fda95b8f41");       // Light Orb
        ABILITIES.put(Archetype.DECOY, "5879ed2b39fa0462c74292f5ca3d188420128b4a63ac75db8c97a094d1ac63f4");     // Shadow Orb
        ABILITIES.put(Archetype.CORONA, "40715491bf2b85c276ffb7017bacb443c789b0e5d465fc33b5f993bd3b420fbd");    // Lunar Eclipse
        // the 1.16.0 types
        ABILITIES.put(Archetype.CONE, "c3687e25c632bce8aa61e0d64c24e694c3eea629ea944f4cf30dcfb4fbce071");      // Fire Orb
        ABILITIES.put(Archetype.TORNADO, "b9c3b20fe984c8dc494be3fc4d81ecfce9afadaddefa7628a5590709574f9367");   // Air Orb
    }

    private static String textures(String hash) {
        String json = "{\"textures\":{\"SKIN\":{\"url\":\"http://textures.minecraft.net/texture/" + hash + "\"}}}";
        return Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }

    /** A custom-textured head item. */
    public static ItemStack head(String hash) {
        ItemStack cached = CACHE.get(hash);
        if (cached != null) return cached.clone();
        ItemStack it = new ItemStack(Material.PLAYER_HEAD);
        if (it.getItemMeta() instanceof SkullMeta meta) {
            UUID id = UUID.nameUUIDFromBytes(("mythicpowers:" + hash).getBytes(StandardCharsets.UTF_8));
            PlayerProfile profile = Bukkit.createProfile(id, "MythicPower");
            profile.setProperty(new ProfileProperty("textures", textures(hash)));
            meta.setPlayerProfile(profile);
            it.setItemMeta(meta);
        }
        CACHE.put(hash, it.clone());
        return it;
    }

    /** The power's textured head, or its own item if it has no texture (so it never shows a blank head). */
    public static ItemStack of(Power power) {
        String hash = POWERS.get(power);
        return hash != null ? head(hash) : new ItemStack(power.icon());
    }

    /** The ability type's textured head, or its own item if it has no texture. */
    public static ItemStack of(Archetype type) {
        String hash = ABILITIES.get(type);
        return hash != null ? head(hash) : new ItemStack(type.icon());
    }

    /** The head as a tiny inline icon inside text (chat, titles, action bar, floating text). */
    public static Component icon(String hash) {
        return Component.object(ObjectContents.playerHead()
                .profileProperty(PlayerHeadObjectContents.property("textures", textures(hash)))
                .build());
    }

    public static Component icon(Power power) {
        String hash = POWERS.get(power);
        return hash != null ? icon(hash) : Component.text(power.glyph(), power.theme().text());
    }
}
