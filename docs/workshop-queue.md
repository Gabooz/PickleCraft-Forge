# Workshop request tracking

The daily Obsidian Workshop check records the exact text of each highlighted
request here before implementation starts. Once work starts, its highlight
markers are removed from the note. In-progress entries remain here until their
implementation and verification are complete, so unhighlighting cannot lose work.

## Ocean zones

Status: Completed. The integrated Minecraft playtest passed, including water at sea level, a submerged ocean floor, and the creative map.

> Add ocean zones to the mod, obviously these ocean zones generate and cluster together to make large oceans. Beaches or cliffs form next to the ocean. In the ocean are also island zones that have 1-2 islands. There are also archipelago zones that have a bunch of clustered islands.


## Carpentry and boats

Status: Completed. The integrated Minecraft playtest verified hot iron and handle shaping, saw assembly, slab cutting, assembling the table, crafting an oar and a boat, and linked table removal.

> Add a carpenter’s table to the mod. The carpenters table is two blocks wide and is made by shift right clicking two places adjacent planks with a new saw item. Saws are only iron right now. Make the carpenters table look like a woodshop table with tools on the side and four legs. Make it have pieces of wood on it and make it look heavy duty and cool.

> Now the boat is made by putting glue (it looks like slime just a tan/white color) or a slimeball on the table with two plank slabs and two oars.

> Plank slabs are made by right clicking a saw on a wood plank on the workbench (the one made from a log) and it returns two slabs. An oar is made by a stick and a slab on the carpenters table and right clicking with the saw.

> A saw is made from a saw blade and a saw handle. The saw handle is made by using a hammer on a plank on the anvil. The saw blade is made by taking a piece of hot iron from the iron furnace and while it’s still hot putting it on the anvil and right clicking. The two parts can be combine with a hammer on the anvil.

## Coastlines, seasons, ground crafting, and campfires

Status: Completed. The integrated playtest passed, including seasonal foliage opacity, ground crafting, five-minute campfire cooking and retrieval, torch placement, burnout, relighting, water extinguishing, and the creative tab and map.

> Leaves are not rendering properly, I'm guessing because of the seasons. The beaches/land that is generated next to the ocean zones should be for the most part ordinary land that has its characteristics linked to the zones next to it. Beaches should be relatively thin and on the very edge of the ocean.

> Torches are made by right clicking sticks on a campfire, the stick is consumed and a torch pops into the world. The campfire also cooks food, it takes 5 minutes generally. The campfire holds up to four items, and they are placed on the four corners of the campfire. Once done they don't overcook but you can rightclick the campfire to take them off. Torches burn out after 40 in game minecraft days (4 seasons/one year) they become unlit torches, and you can relight them with a flint and steel. Water also delights torches (instead of destroying them)

> Once you switch seasons in the map, everything unrenders. Also make the wood block in the stack to make the wooden hoe smaller and look like it's stacked on top of the other items (or under them)

> You have to shift slick to place planks or any future block on the ground for crafting

## Beach grade, hammer upgrade, and ignition crafting

Status: Completed. Build and integrated playtest passed, including campfire assembly and ignition, fire starter durability, stone hammer conversion, and the flint and steel recipe.

> Right now the beach goes below sea level turns into a biome and creates a wall up to sea level. It should remain beach all the way to the sea, and stop at sea level.

> Stone Hammers should be able to be upgraded to iron with an ingot on the anvil

> A campfire is made by shift clicking 4 logs onto the ground. They are placed one by one as they are in the campfire model. Once all four are placed a flint and steel is used to light the fire.

> Make a new fire starter tool that's made by placing two sticks and right clicking on the stack on the ground. It does everything a flint and steel does just it only has 30 uses

> Speaking of flint and steel that's made by using a hammer on flint and steel on the anvil

## Sailboats

Status: Completed. The integrated playtest verified carpenter's table assembly, entity spawning, recovery as a sailboat, fifteen percent more forward thrust on water, the creative tab and the Creative Zone Map. The item model was reviewed beside the oak boat.

> Sailboats. Make a boat with an added sail to it, and make it go a little faster than an ordinary boat.


## Three-wide railway and steam locomotive

Status: In progress. The milestone passed the Forge build and integrated playtest. It covers the three-block railway, locomotive and tender, controls, three-coal startup, five-minute moving fuel intervals, support collapse, coal generation, the creative tab and the Creative Zone Map. Routes are straight and level, and the build uses the existing workbench and carpenter’s table. The remaining fuel alternatives need the design of a villager hiring and mining system and a magic heat source. Neither system exists in the mod yet. The documentary line is a personal research note.

> The Train

> 3 blocks tall and wide, and 10 blocks long. The Coal cart is 4 blocks long. The train has 4 sets of big wheels and 1 set of small wheels at the front. It has a bell and a smock stack. It has a large locomotive lamp on the top of the front. The carriage has 2 levers, a throttle lever, and a brake lever. Inside the carriage is also the furnace and a chute from the coal cart. To get the locomotive to full steam, it takes 3 coal, then 1 coal per 5 minutes of the train going. Now the thing is that it's not super fun to have to use coal every time you use a train tbh, but there are easy ways to get coal. If you have access to a coal mine, it's everywhere, you can hire villagers to mine for you, and there are other ways to make it work out, for instance you can use magic to heat up the water instead actually.

> The Tracks

> The tracks are three blocks wide. The player must assemble them by placing down rails and sleepers and hammering in the ties (not actually laborious you just gotta have the hammer in one hand and the sleepers in the other). The rails are placed as blocks, and you can change their orientation with the hammer. Placed rails will copy the orientation of the rail they're placed next to. The same with the sleepers. A rail or sleeper placed on sand or other unsteady ground will break the block and drop like an anvil if a train passes over it.

> The Assembly

> Gee I'm gonna have to watch a train documentary for this.

> So... actually I slept on the idea and I realized I needed to scale it down a bit. And this is important for the next lesson, which is, that since we are not perfect, and we are relying on a concept of perfection that exists outside of ourselves, we should never rely on our own work as the standard, instead we should allow change in the pursuit of this perfection.

> Now what I realized was that I hadn't implemented the idea of trains with the rest of the game in mind.

> In fact it goes far deeper than that, I totally forgot to think what trains are supposed to even do!! That's how mixed up you can get.

> So what is the train supposed to do in the world?

> It's a fast and easy way to get from one set place to another.

> So if it's a fast and easy way, then I can't make the construction of the tracks and train too cumbersome.

> I think I should make the train and tracks 3 blocks wide instead of 5. The coal use still makes sense, in my head, long distance travel should be a big consideration in this mod. But I have to ensure that using the train has advantages over other forms of transport, because the train is still expensive, takes preparation and thought, costs something to use, and is set to wherever the tracks go. So that must be a large consideration.


## Instrument HUD, Season Calendar, and open barrels

Status: Completed. The integrated playtest verified the creative tab, existing spawn eggs, the Creative Zone Map, and calendar sync in all six single-item slots. The save contains all six equipped calendars, and a gameplay capture shows all four full dials and both compact dials. The calendar item uses the vanilla clock model and texture. Open-barrel rendering doubles the requested item scale up to the available interior bounds.

> Add six hud spot capabilities, on for each corner of the screen, each a square, and then add two on the bottom and left of the top right spot that are smaller. Then add six inventory slots to the right of the inventory gui, and make them only able to hold one item each. When and item is put in a slot, that represents a hud spot being used for that item.

> Actually wait, make them instrument slots, so they appear in the hud slots, but they aren't necessarily just for information.

> For the open barrel make every rendered item 2x bigger while still keeping the bounds of the rendered item solidly inside of the barrel.

> Add a calander item to the game. It can be put in an instrument slot, and when this is done the spot it's in in the hud now shows the season and how far into the season the world is in. It doesn't have any text or numbers, it's a circle showing a graphic of the season and on the side a circle that looks like its attached to the main circle as a pivot. The circle is open, so that it highlights rather than obscures, and it has three options, one on top of the other in a curved line which is along the main circle. The three options indicate the progression of the season. For spring it's a red flower leaning left, then a yellow flower upright, then a blue flower leaning right. For summer, it's the sun on the left, then the sun in the sky, then the sun on the right. For fall it's an orange tree, then an orange tree with leaves falling, then a tree with no leaves. For winter... um... It's a snowman starting on the left then in the center then the right and in each one he's in a different pose, so on the left, his arms are outstretched with one arm raised up towards the center and the other lowered. The next his arms are just normal, then the last one is the first just flipped. The calander hud element should look like it's made of gold or something like that, and it should look really cool and fun. Also there should be a variant made for the smaller hud spots, just make it the same but without the indicator of how far into the season you are. So just a circle. Also obviously ensure that every hud spot has a flipped and corrected orientation for the element. And ensure that this is the way it is for all future hud elements. Every hud element in the future has variations for every spot and every variation is payed equal attention. And the smaller spots are smaller and have only essential information.

## Seasonal traders and trade reputation

Status: Completed. The visit and unlock milestone passed the Forge build and integrated playtest. Three named visitors use the vanilla wandering trader. The general visitor offers pumpkin seeds for wheat, and the farming visitor exchanges 16 wheat for a Season Calendar. The player can choose their next seasonal visitor in chat or with /picklecraft-trader. Verified default and chosen visits, both unlock thresholds, the calendar exchange, one-day expiration, and calendar and seed entries in the PickleCraft tab. The Creative Zone Map marks nearby visitors with T. The second milestone adds saved player reputations, specialty join lines, a mine title screen after disconnecting, the vanilla dripstone-cave soundtrack during mining reputation, and a gold hotbar selector for held pickaxes. Gold Rush is awarded after 32 iron, gold, or coal ores. /picklecraft-news opens the world newspaper, including the first melon harvest after unlocking farming. The Farming Trader trades one pumpkin for four melon seeds, which are also in the creative tab. The Creative Zone Map explains the trades, objective, and newspaper. The playtest verified progression and the client sync, and captured the newspaper, gold hotbar, and title menu. Readback confirmed that the player reputation, advancement, and world stories persisted.

> Every season a trader visits for a day. But the player has to choose beforehand which trader comes. There's a default trader that comes if you don't choose, but there are specialized traders that come if you do the right thing. So the one from whom you can unlock the calendar from is the Farmer trader.

> there are certain actions that build up points towards certain traders. Once you cross the threshhold the trader actually visits you at that moment. Then afterwards that trader is unlocked. And the visit is announced in green text, so like: "The Farming Trader has arrived" and then an option to have the farm trader visit next time appear

> make it funny too so like the player has to do a ridiculously farmerlike thing first and that's ideally when the trader appears. So the players holding a stack of pumpkins in their hand that they just harvested, and then BAM the farmer trader appears in the most farmer trader way possible

> if the player for some reason has over six picks in their inventory. The mining trader appears and says "my my my that's quite the quantity of pickaxes you've got there. you wouldn't be interested in a bit of MINING would you?"

> then until a player unlocks the next trader, the game acts kind of like youtube or something and keeps on acting like you've got an unhealthy obsession with whatever trade it was that the trader noticed

> like every time you leave that server or world the minecraft game sets the menu background to mining imagery, every time the player joins the text is "Hide your gold everyone! player is on the server!". There's also mining music that plays only when it's what the game thinks you like. Also the gui inventory selector thing that's over what item your holding turns gold when you're selecting a pickaxe. Also the game treats mining as a win condition in some way as well. Basically the game just overhypes mining

> there can be a news page in the game that reports what different players are doing. "PLAYERS FARMING RAMPAGE KNOWS NO END: If pumpkins weren't enough, player has now added watermelons to their ever expanding farming variety! 'I just love farming' player remarks, covered with dirt and hay.
