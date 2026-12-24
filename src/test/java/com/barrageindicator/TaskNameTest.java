package com.barrageindicator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Test;

/**
 * Task names that are not a plain plural of their monsters find the right monsters, and only them.
 * Monster names from the OSRS Wiki pages Slayer task/<task> (read 2026-10-15).
 */
public class TaskNameTest
{
	private static void finds(String task, String... monsters)
	{
		for (String m : monsters)
		{
			assertTrue(m + " is on the task " + task, PileCalc.matches(m, task, ""));
		}
	}

	private static void skips(String task, String... monsters)
	{
		for (String m : monsters)
		{
			assertFalse(m + " is not on the task " + task, PileCalc.matches(m, task, ""));
		}
	}

	@Test
	public void irregularTaskNames()
	{
		finds("Jellies", "Jelly", "Warped jelly", "Chilled jelly", "Vitreous Jelly", "Vitreous Warped Jelly", "Vitreous Chilled Jelly");
		finds("Lizardmen", "Lizardman", "Lizardman shaman", "Lizardman brute");
		finds("Elves", "Elf Warrior", "Elf Archer", "Iorwerth Warrior", "Iorwerth Archer", "Reanimated elf");
		finds("Spiritual creatures", "Spiritual ranger", "Spiritual mage", "Spiritual warrior");
		finds("Aberrant spectres", "Aberrant spectre", "Abhorrent spectre", "Deviant spectre", "Repugnant spectre");
		finds("Fossil island wyverns", "Ancient Wyvern", "Long-tailed Wyvern", "Spitting Wyvern", "Taloned Wyvern");
		finds("Wolves", "Big Wolf", "Desert Wolf", "Dire Wolf", "Ice wolf", "Jungle wolf");
		finds("Dwarves", "Dwarf", "Chaos dwarf", "Black Guard", "Black Guard Berserker", "Dwarf gang member");
		finds("Warped Creatures", "Warped Terrorbird", "Warped Tortoise", "Mutated Terrorbird", "Mutated Tortoise");
		// the superior ones
		finds("Dust devils", "Dust devil", "Choke devil");
		finds("Nechryael", "Nechryael", "Greater Nechryael", "Nechryarch");
	}

	@Test
	public void onlyThoseMonsters()
	{
		skips("Elves", "Skeleton", "Shelob");
		skips("Wolves", "Werewolf");
		skips("Fossil island wyverns", "Skeletal Wyvern");
		skips("Nechryael", "Death spawn");
		skips("Jellies", "Smoke devil");
		skips("Smoke devils", "Jelly");
	}

	@Test
	public void plainPluralsStillWork()
	{
		finds("Smoke devils", "Smoke devil", "Nuclear smoke devil");
		finds("Abyssal demons", "Abyssal demon", "Greater abyssal demon");
		finds("Kalphites", "Kalphite Worker", "Kalphite Soldier");
		finds("Tzhaar", "TzHaar-Ket", "TzHaar-Xil");
		finds("Ankou", "Ankou");
		finds("Hellhounds", "Hellhound");
		skips("Dust devils", "Ankou");
	}

	/** The undead of the task's page (OSRS Wiki, Slayer task/Zombies, revision 15327782): the raid's Undead binder is not one. */
	@Test
	public void notEveryUndeadIsAZombie()
	{
		finds("Zombies", "Zombie", "Undead one", "Undead Druid", "Undead Lumberjack", "Undead cow", "Undead chicken",
			"Undead Zealot");
		skips("Zombies", "Undead binder");
	}

	@Test
	public void aJelliesTaskOnTheWholePath() throws Exception
	{
		TestWorld w = new TestWorld();
		w.onlyTask = true;
		w.task = "Jellies";
		w.taskLeft = 120;
		w.addMany("Warped jelly", 50, 50, 4);
		w.addMany("Skeleton", 50, 50, 3);
		List<BarrageIndicatorPlugin.Pile> piles = w.run();
		assertEquals(TestWorld.show(piles), 1, piles.size());
		assertEquals(4, piles.get(0).hits);
	}

	@Test
	public void anElvesTaskLeavesSkeletonsOut() throws Exception
	{
		TestWorld w = new TestWorld();
		w.onlyTask = true;
		w.task = "Elves";
		w.taskLeft = 120;
		w.addMany("Skeleton", 50, 50, 5);
		assertTrue(TestWorld.show(w.run()), w.run().isEmpty());
		w.addMany("Iorwerth Warrior", 60, 60, 3);
		List<BarrageIndicatorPlugin.Pile> piles = w.run();
		assertEquals(TestWorld.show(piles), 1, piles.size());
		assertEquals("Iorwerth Warrior", piles.get(0).npc.getName());
	}

	/** Monsters the OSRS Wiki counts for a task under a name the task's does not give (Slayer task pages, read 2026-12-24). */
	@Test
	public void theOtherMonstersOfATaskCountToo()
	{
		String[][] counted = {{"Pyrefiends", "Pyrelord"}, {"Pyrefiends", "Infernal pyrelord"}, {"Pyrefiends", "Flaming pyrelord"},
			{"Lesser Nagua", "Earthen Nagua"}, {"Scabarites", "Small scarab"}, {"Vampyres", "Vyrewatch"},
			{"Vampyres", "Vyrewatch Sentinel"}, {"Vampyres", "Venator"}, {"Ogres", "Ogress Warrior"}, {"Ogres", "Ogress Shaman"},
			{"Ogres", "Mogre"}, {"Ogres", "Zogre"}, {"Ogres", "Skogre"}, {"Spiders", "Araxyte"}, {"Spiders", "Dreadborn Araxyte"},
			{"Monkeys", "Tortured gorilla"}, {"Monkeys", "Demonic gorilla"}, {"Black demons", "Demonic gorilla"},
			{"Greater demons", "Tormented Demon"}, {"Ghosts", "Revenant knight"}, {"Ghosts", "Tortured soul"},
			{"Ghosts", "Forgotten Soul"}, {"Skeletons", "Skeletal Mystic"}, {"Zombies", "Undead Druid"}, {"Zombies", "Zogre"},
			{"Hill giants", "Cyclops"}, {"Wyrms", "Lava Strykewyrm"}, {"Birds", "Chicken"}, {"Birds", "Terrorbird"},
			{"Dogs", "Jackal"}, {"Dogs", "Temple Guardian"}, {"Cows", "Buffalo"}, {"Scorpions", "Lobstrosity"},
			{"Shades", "Riyl shadow"}, {"Custodian Stalkers", "Ancient Custodian"}};
		StringBuilder missing = new StringBuilder();
		for (String[] c : counted)
		{
			if (!PileCalc.matches(c[1], c[0], ""))
			{
				missing.append(c[1]).append("; ");
			}
		}
		org.junit.Assert.assertEquals("", missing.toString());
		org.junit.Assert.assertFalse("jogres do not count", PileCalc.matches("Jogre", "Ogres", ""));
	}

	/**
	 * A name that holds the task's word and is not of the task (OSRS Wiki): revenants count for the revenants and ghosts
	 * tasks only, and Terror dogs and Fever spiders are tasks of their own.
	 */
	@Test
	public void aMonsterOfAnotherTaskDoesNotCount()
	{
		String[][] others = {{"Hellhounds", "Revenant hellhound"}, {"Goblins", "Revenant goblin"}, {"Hobgoblins", "Revenant hobgoblin"},
			{"Pyrefiends", "Revenant pyrefiend"}, {"Dark beasts", "Revenant dark beast"}, {"Dogs", "Terror dog"},
			{"Spiders", "Fever spider"}, {"Hill giants", "Revenant cyclops"}, {"Birds", "Warped Terrorbird"},
			{"Birds", "Mutated Terrorbird"}};
		StringBuilder wrong = new StringBuilder();
		for (String[] c : others)
		{
			if (PileCalc.matches(c[1], c[0], ""))
			{
				wrong.append(c[1]).append("; ");
			}
		}
		org.junit.Assert.assertEquals("", wrong.toString());
		// their own tasks, and the names the player adds, count them
		org.junit.Assert.assertTrue(PileCalc.matches("Revenant hellhound", "Revenants", ""));
		org.junit.Assert.assertTrue(PileCalc.matches("Terror dog", "Terror dogs", ""));
		org.junit.Assert.assertTrue(PileCalc.matches("Fever spider", "Fever spiders", ""));
		org.junit.Assert.assertTrue(PileCalc.matches("Warped Terrorbird", "Warped creatures", ""));
		org.junit.Assert.assertTrue(PileCalc.matches("Revenant hellhound", "Hellhounds", "revenant"));
		org.junit.Assert.assertTrue(PileCalc.matches("Hellhound", "Hellhounds", ""));
	}
}
