"""What the pages say about each animal. Numbers come from the release, see sharks_data.py.

One entry: group, the sentence under the title, then the paragraphs. `feed` is (what it
wants, what you get), `also` holds other headings with their text.
"""
GROUPS = {
    "hunters": "Big hunters",
    "giants": "Gentle giants",
    "small": "Small sharks",
    "others": "Fish, krill and sea lions",
    "strange": "Axodiles and other oddities",
}
FISH, KRILL = "Fish Bucket", "Krill Bucket"
CALM = "It leaves you alone as long as you leave it alone. Hit it and it fights back."
RULE = " If the server turned on the game rule for aggressive sharks, it hunts you on sight."

SPECIES = {
    "megalodon": dict(
        group="hunters", short="The biggest animal of the mod. It has 150 health and swims in the deep cold.",
        danger="touch",
        text=["Do not touch it. Whoever bumps into a megalodon is marked as Prey for 3 seconds, and it bites whoever carries that mark. One bite does 20 damage, as much as a player without armor has health.",
              "It hunts almost every other shark, whale sharks included. Only guardians and cookiecutter sharks dare to attack it.",
              "It is rare: in a deep cold ocean, axodiles and blue sharks appear at least five times as often."],
        feed=(FISH, "Jaws and Frenzy III, both for 5 minutes. No other shark gives two effects for fish."),
        also={"Let it give birth to a land shark": "Feed it an [Egg Capsule](start/tame/#a-land-shark). A [land shark](animals/land_shark/) hatches after about 11 minutes.",
              "Megalodon Tooth": "The tooth does not come from killing a megalodon. It appears when a megalodon kills a [greater axodile](animals/greater_axodile/). You need it for the [spetum](things/gear/#spetum)."}),
    "greatwhiteshark": dict(
        group="hunters", short="The classic. It lives in the plain ocean and gives you Jaws for a bucket of fish.",
        danger="calm",
        text=[CALM + RULE + " Its bite does 15 damage.",
              "It keeps away from megalodons, tiger sharks and dolphins."],
        feed=(FISH, "Jaws for 5 minutes. You also earn the advancement \"You're gonna need a bigger boat.\""),
        also={"Deep Blue": "Name a great white **Deep Blue** with a name tag. It gets its own skin and grows by a third."}),
    "tiger_shark": dict(
        group="hunters", short="Trades a shark tooth for a bucket of fish. That makes it the way to your first weapon.",
        danger="calm", text=[CALM + RULE, "It eats nearly everything: turtles, dolphins, squid, sea lions, drowned, even guardians. It follows you when you hold raw cod, raw salmon or a Fish Bucket."],
        feed=(FISH, "One Shark Tooth. Four make a [Shark Tooth Club](things/gear/#shark-tooth-club), three make the tips of a [trident](things/gear/#a-trident-you-can-craft)."),
        also={"Kamakai": "Name a tiger shark **Kamakai** with a name tag and it grows by a fifth."}),
    "bull_shark": dict(
        group="hunters", short="Short temper. Whoever bumps into it is prey.",
        danger="touch",
        text=["Touch it and you are marked as Prey for 3 seconds. Bull sharks, megalodons and oceanic whitetips attack whoever carries that mark." + RULE,
              "It hunts almost anything that falls into the water, from horses and cows to pillagers and ravagers."],
        feed=(FISH, "Jaws for 2 and a half minutes. You also earn the advancement \"You're gonna need a bigger boat.\"")),
    "whitetip_shark": dict(
        group="hunters", short="Hunts monsters, and leaves their heads behind.",
        danger="touch",
        text=["Touch it and you are marked as Prey for 3 seconds. It bites whoever carries that mark." + RULE,
              "It is the only shark that hunts skeletons, zombies, piglins and witches."],
        also={"Heads and emeralds": "What it kills drops something on top of the usual loot: a zombie head, skeleton skull, creeper head or piglin head from that monster, a turtle scute from a turtle and an emerald from a villager. So lead monsters into the water near a whitetip."}),
    "mako_shark": dict(
        group="hunters", short="The fastest shark. It leaps out of the water after its target.",
        danger="calm",
        text=[CALM + RULE + " Then a boat is no safe place: a mako just below the surface jumps at whoever sits above it.",
              "It races after barracudas. A wounded mako goes into a frenzy for 30 seconds."],
        feed=(FISH, "Frenzy III for 5 minutes: you swim faster and are harder to push around."),
        also={"Bone meal": "Whatever a mako kills also leaves one bone meal."}),
    "blue_shark": dict(
        group="hunters", short="A shy hunter that calls its own kind for help.",
        danger="calm",
        text=["It flees from bigger sharks, dolphins and guardians. Hit one and the others of its kind come to help it." + RULE],
        feed=(FISH, "One turtle scute, without raising a turtle. Scutes also turn axoleather into [axoscutes](things/gear/#jagged-armor).")),
    "lemon_shark": dict(
        group="hunters", short="Lives in warm water and gives you suckers, the cure for bleeding.",
        danger="calm",
        text=["Hit one and the others of its kind come to help it." + RULE, "It follows you when you hold raw cod, raw salmon or a Fish Bucket."],
        feed=(FISH, "One Sucker. It stops [Bleeding](things/potions/#effects), and you brew the Potion of Sealing with it."),
        breed="Raw Cod"),
    "goblin_shark": dict(
        group="hunters", short="Comes up from the deep cold ocean at night.",
        danger="calm", text=[CALM + RULE + " Its bite does 12 damage.", "It only appears at night and is rare."]),
    "greenland_shark": dict(
        group="hunters", short="Slow, old and worth a visit: it gives you the Tide armor trim.",
        danger="calm",
        text=["The slowest shark of all. " + CALM + RULE, "It likes rotten flesh and follows you when you hold some. It hunts zombies, husks, drowned, phantoms, horses and polar bears."],
        feed=(FISH, "One **Tide armor trim template** and one Axoscute. You need the template for the [Maelstrom Bow](things/gear/#maelstrom-bow), and there is no other easy way to get it: in Minecraft it only drops from elder guardians, and only sometimes.")),
    "thresher_shark": dict(
        group="hunters", short="Hits with its tail. Feed it and you can dash through the water.",
        danger="calm",
        text=[CALM + RULE, "It stops, swings its long tail and hits up to three victims in front of it, for twice the damage of its bite. It can do that every 5 seconds."],
        feed=(FISH, "3 dash charges. Each one shoots you through the water, or through the rain, like a trident with Riptide III."),
        also={"How to dash": "Hold an item that does nothing on its own, such as a stick, and use it while you are in water or rain. The number of charges stands beside your hotbar. You can hold up to 99, and you lose them when you die."},
        picture=("dash", "A dash charge shoots you forward, faster than you can swim.", "A diver shoots through the water past a thresher shark")),
    "whale_shark": dict(
        group="giants", short="Over 10 blocks long, and it never bites.",
        danger="peace",
        text=["It lives on krill. Pilot fish and remoras travel with it."],
        feed=(KRILL, "Conduit Power III for 5 minutes: you breathe, see and dig under water."),
        breed="Krill"),
    "basking_shark": dict(
        group="giants", short="A slow giant that swallows krill. Its gift pulls treasure towards you.",
        danger="peace",
        text=["It swims after krill with its mouth open and never bites anyone. It follows you when you hold a Krill Bucket."],
        feed=(KRILL, "Resistance III and Vortex, both for 5 minutes. With Vortex, items and experience in the water within 8 blocks drift to you, and you gather one point of experience every second while you are in the water.")),
    "megamouth_shark": dict(
        group="giants", short="Rises from the deep at night. Rare, and harmless.",
        danger="peace",
        text=["It lives on krill, never bites and only appears at night. It follows you when you hold a Krill Bucket."],
        feed=(KRILL, "Mega Mouth for 5 minutes: you swallow food and drinks at once.")),
    "nurse_shark": dict(
        group="small", short="Your first pet shark. It swims with you and heals you.",
        danger="calm", text=["A quiet shark of the warm and plain oceans. It fights back when hit." + RULE + " A tame one never hunts its owner."],
        feed=(FISH, "Heals you at once. You can feed it again after 30 seconds, not 5 minutes."),
        tame="Raw Cod", breed="Raw Cod",
        also={"What a tame one does": "While you are in the water it swims to you, keeps up with you and attacks who attacks you or whom you attack. Touch it and you get Regeneration."}),
    "leopard_shark": dict(
        group="small", short="A pet you can carry in a bucket.",
        danger="calm", text=["It lives along beaches and in mangrove swamps too, so you can find one without a boat." + RULE + " A tame one never hunts its owner."],
        tame="Raw Cod", breed="Raw Cod", bucket=True,
        also={"What a tame one does": "It follows you in the water and fights at your side. Click it with an empty hand and it stays where it is, click again and it follows. In a bucket it keeps its name, its health and its owner."}),
    "blacktip_reef_shark": dict(
        group="small", short="A small shark for your aquarium.",
        danger="calm", text=[CALM + RULE + " Its own kind comes to help it."], breed="Raw Cod", bucket=True),
    "bonnethead_shark": dict(
        group="small", short="The only shark that eats plants.",
        danger="calm", text=["It grazes: tall seagrass turns into short seagrass where it swims. It follows you when you hold seagrass." + RULE],
        breed="Seagrass", bucket=True),
    "sawshark": dict(
        group="small", short="A rare little shark with a saw for a nose.",
        danger="calm", text=[CALM + RULE + " It only lives in the deep lukewarm ocean."], bucket=True),
    "angelshark": dict(
        group="small", short="Lies buried in the sand. Feed it and it digs up treasure.",
        danger="calm",
        text=["When it is hungry it hides in the seabed and leaps at small fish that come close. It never hunts players, not even with the game rule on."],
        feed=(FISH, "It digs up one item of a warm ocean ruin, the kind you brush out of suspicious sand. It needs sand or gravel nearby. If there is none, it says so and you keep the bucket."),
        picture=("dig", "It pushes its nose into the sand. This time an emerald comes out.", "An angelshark digs in the sand beside a diver, an emerald lies next to it")),
    "cookiecutter_shark": dict(
        group="small", short="Tiny and nasty. It clings to its victim and drains it.",
        danger="calm",
        text=["It bites round pieces out of nearly every big animal in the sea. It clings to its victim for 10 seconds and hurts it all the time." + RULE],
        picture=("cling", "The moment of the bite. Right after it you no longer see the shark, only the effect Parasite.", "A cookiecutter shark bites a diver in the back"),
        bucket=True,
        also={"When one clings to you": "The shark disappears and you get the effect Parasite. After 10 seconds it lets go and swims on. The Potion of Sealing ends it at once.",
              "Pull one off": "You can't do it to yourself. Right-click another player or an animal that has one, with an empty hand. You keep the shark as an item.",
              "Use it as a weapon": "Take it out of its bucket on the crafting table, or pull one off. Hit a creature with it and it clings to that creature."}),
    "sea_lion": dict(
        group="others", short="Rests on the beach and plays catch with what you drop.",
        danger="calm",
        text=["Drop any item that is not fish near a few of them, and they throw it to each other. They never touch what someone lost by dying.",
              "It flees onto land when a big shark comes. On land it looks around, or dances."],
        breed="Raw Cod"),
    "barracuda": dict(
        group="others", short="Fast, always hungry, and drawn to shiny armor.",
        danger="armor",
        text=["**Metal glitters under water.** A barracuda within 8 blocks attacks whoever wears chainmail, iron, gold, diamond or netherite armor in the water, even with the game rule off. Leather, a turtle shell and [Jagged armor](things/gear/#jagged-armor) do not glitter.",
              "It bursts forward when prey is near." + RULE], bucket=True),
    "remora": dict(
        group="others", short="Swims with the big sharks and drops the sucker, the cure for bleeding.",
        danger="peace", text=["It stays close to big sharks, turtles and dolphins and never bites. Look for remoras around a whale shark."], bucket=True),
    "pilot_fish": dict(
        group="others", short="A striped fish that follows big sharks.",
        danger="peace", text=["It travels in groups of 3 to 5 with big sharks, turtles and dolphins. You can cook it, and it is good for a Fish Bucket."], bucket=True),
    "sardine": dict(
        group="others", short="Swims in shoals. Dolphins love it.",
        danger="peace", text=["A shoal of sardines appears in every ocean. Dolphins hunt them, and a sardine you drop heals a dolphin."], bucket=True),
    "krill": dict(
        group="others", short="Food for the giants. Three of them fill a bucket.",
        danger="peace", text=["Krill live in every ocean in swarms of 5 to 12. One hit is enough. Collect 3 for a Krill Bucket, and look around: where there is krill, there may be a whale shark."]),
    "axodile": dict(
        group="strange", short="Part axolotl, part crocodile. It always hunts you.",
        danger="always",
        text=["**This one does not care about the game rule.** It hunts players and nearly everything else that lives, in the water, on the shore and through the ice of a frozen ocean.",
              "It leaps at a target up to 12 blocks away. Thin ice above it melts, thick ice breaks. Whoever hits it with a weapon in hand starts to bleed, so use a bow or a trident you throw. It has as much armor as a player in full diamond.",
              "Megalodons, great whites and tiger sharks scare it off."]),
    "greater_axodile": dict(
        group="strange", short="The armored big one. It rolls into you, and it always hunts you.",
        danger="always",
        text=["**This one does not care about the game rule.** It hunts players, villagers, iron golems and even wardens. Its armor of 30 is the most that Minecraft allows.",
              "On land it rolls itself up and charges. Rolled up, no arrow gets through. When it runs into a wall it is dazed for 3 seconds: that is your moment. Hitting it with a weapon in hand makes you bleed.",
              "Let someone else do the work: megalodons hunt it."],
        picture=("roll", "It rolled into a wall. You have 3 seconds, but its bite still reaches you up close.", "A greater axodile lies dazed with its nose against a stone wall, a player with a bow stands behind it")),
    "thalassoger": dict(
        group="strange", short="A raider with a shark spell. It comes with pillager raids.",
        danger="always",
        text=["It joins raids from the third wave on. It sends magic seeker sharks that follow you, up to 15 blocks away. One does 10 damage and goes through armor, but a raised shield stops it.",
              "It glows while it has a victim."],
        also={"Maelstrom": "It sometimes drops the Maelstrom, about every fourth time. With it you make the [Maelstrom Bow](things/gear/#maelstrom-bow)."}),
    "land_shark": dict(
        group="strange", short="A shark that walks, and the strongest pet of the mod.",
        danger="calm",
        text=["It never appears by itself. You feed an Egg Capsule to a megalodon and it gives birth to one: [here is how](start/tame/#a-land-shark).",
              "A wild one stays where it hatched until you tame it."],
        tame="Raw Cod", breed="Raw Cod",
        also={"What a tame one does": "It follows you, attacks who attacks you or whom you attack, and bites for 10 damage. Click it to make it sit, click again to let it walk. In the water it swims very fast. Raw cod heals it."}),
    "shark_minion": dict(
        group="strange", short="A little helper that collects fish for you.",
        danger="calm",
        text=["It hatches from a Mutated Egg that you throw. You find the egg in chests of pillager outposts and woodland mansions."],
        tame="Raw Cod", breed="Raw Cod",
        also={"What a tame one does": "It follows and defends you and picks up fish that lie around, up to 64. Give it an empty bucket, and after 3 seconds it hands you a **Fish Bucket** made from one of them. That is the cheapest way to Fish Buckets."}),
}
