package com.hbm.items.gt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.hbm.inventory.FluidStack;
import com.hbm.inventory.RecipesCommon.AStack;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.CentrifugeRecipes;
import com.hbm.inventory.recipes.CrystallizerRecipes;
import com.hbm.inventory.recipes.CrystallizerRecipes.CrystallizerRecipe;
import com.hbm.inventory.recipes.ShredderRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipes.ChanceOutput;
import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import com.hbm.util.Tuple.Pair;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraftforge.oredict.OreDictionary;

/**
 * GregTech's ore chain on NTM's machines: ore, Rock Mill (crushed), cauldron (purified), Centrifuge (centrifuged),
 * Chemical Plant (crystal), Shredder (powder), with the byproducts GTNH gives each ore as tiny powders.
 */
public class GtMaterials {

	private static final String GROUP_CRUSHING = "autoswitch.crushing";
	private static final String GROUP_BATH = "autoswitch.gtbath";
	private static final float ROCK_MILL_BYPRODUCT_CHANCE = 0.2F;
	private static final float BATH_BYPRODUCT_CHANCE = 0.5F;
	private static final int ACIDIZER_WASH_TIME = 100;
	private static final int ACIDIZER_WASH_WATER = 250;
	private static final int TINY_PER_POWDER = 9;
	private static final int SMALL_PER_POWDER = 4;

	private static class Element {
		final String key;
		final int index;
		final boolean isNew;
		final Supplier<Item> ingot;
		final Supplier<Item> powder;
		final Supplier<Item> crystal;

		Element(String key, int index, boolean isNew, Supplier<Item> ingot, Supplier<Item> powder, Supplier<Item> crystal) {
			this.key = key;
			this.index = index;
			this.isNew = isNew;
			this.ingot = ingot;
			this.powder = powder;
			this.crystal = crystal;
		}
	}

	private static class OreType {
		final String key;
		final int index;
		final String input;
		final boolean hasBlock;
		final Element main;
		final Element[] byproducts;

		OreType(String key, int index, String input, boolean hasBlock, Element main, Element[] byproducts) {
			this.key = key;
			this.index = index;
			this.input = input;
			this.hasBlock = hasBlock;
			this.main = main;
			this.byproducts = byproducts;
		}
	}

	private static final List<Element> ELEMENTS = new ArrayList<>();
	private static final Map<String, Element> ELEMENT_BY_KEY = new HashMap<>();
	private static final List<OreType> ORES = new ArrayList<>();
	private static final Map<String, OreType> ORE_BY_KEY = new HashMap<>();
	private static final Map<String, Supplier<ItemStack>> FINAL_OUTPUT = new HashMap<>();

	private static ItemGtMaterial raw;
	private static ItemGtMaterial dust;
	private static ItemGtMaterial crushed;
	private static ItemGtMaterial purified;
	private static ItemGtMaterial centrifuged;
	private static ItemGtMaterial ingot;
	private static ItemGtMaterial powder;
	private static ItemGtMaterial crystal;
	private static ItemGtMaterial small;
	private static ItemGtMaterial tiny;

	public static void register() {
		element("iron", () -> Items.iron_ingot, () -> ModItems.powder_iron, () -> ModItems.crystal_iron);
		element("gold", () -> Items.gold_ingot, () -> ModItems.powder_gold, () -> ModItems.crystal_gold);
		element("copper", () -> ModItems.ingot_copper, () -> ModItems.powder_copper, () -> ModItems.crystal_copper);
		element("tin", () -> ModItems.ingot_tin, () -> ModItems.powder_tin, () -> ModItems.crystal_tin);
		element("lead", () -> ModItems.ingot_lead, () -> ModItems.powder_lead, () -> ModItems.crystal_lead);
		element("zinc", () -> ModItems.ingot_zinc, () -> ModItems.powder_zinc, () -> ModItems.crystal_zinc);
		element("nickel", () -> ModItems.ingot_nickel, () -> ModItems.powder_nickel, () -> ModItems.crystal_nickel);
		element("cobalt", () -> ModItems.ingot_cobalt, () -> ModItems.powder_cobalt, () -> ModItems.crystal_cobalt);
		element("aluminium", () -> ModItems.ingot_aluminium, () -> ModItems.powder_aluminium, () -> ModItems.crystal_aluminium);
		element("titanium", () -> ModItems.ingot_titanium, () -> ModItems.powder_titanium, () -> ModItems.crystal_titanium);
		element("tungsten", () -> ModItems.ingot_tungsten, () -> ModItems.powder_tungsten, () -> ModItems.crystal_tungsten);
		element("uranium", () -> ModItems.ingot_uranium, () -> ModItems.powder_uranium, () -> ModItems.crystal_uranium);
		element("thorium", () -> ModItems.ingot_th232, () -> ModItems.powder_thorium, () -> ModItems.crystal_thorium);
		element("lithium", null, () -> ModItems.powder_lithium, () -> ModItems.crystal_lithium);
		element("beryllium", () -> ModItems.ingot_beryllium, () -> ModItems.powder_beryllium, () -> ModItems.crystal_beryllium);
		element("niobium", () -> ModItems.ingot_niobium, () -> ModItems.powder_niobium, () -> ModItems.crystal_niobium);
		element("bismuth", () -> ModItems.ingot_bismuth, () -> ModItems.powder_bismuth, null);
		element("arsenic", () -> ModItems.ingot_arsenic, null, null);
		element("cadmium", () -> ModItems.ingot_cadmium, () -> ModItems.powder_cadmium, null);
		element("lanthanum", () -> ModItems.ingot_lanthanium, () -> ModItems.powder_lanthanium, null);
		element("neodymium", null, () -> ModItems.powder_neodymium, null);
		element("cerium", null, () -> ModItems.powder_cerium, null);
		element("caesium", null, () -> ModItems.powder_caesium, null);
		element("gallium", () -> ModItems.ingot_gallium, () -> ModItems.powder_gallium, null);
		element("iridium", () -> ModItems.ingot_iridium, null, null);
		element("palladium", () -> ModItems.ingot_palladium, null, null);
		element("tantalum", () -> ModItems.ingot_tantalium, () -> ModItems.powder_tantalium, null);
		element("sulfur", null, () -> ModItems.sulfur, () -> ModItems.crystal_sulfur);
		newElement("vanadium");
		newElement("silver");
		newElement("platinum");
		newElement("manganese");
		newElement("chromium");
		newElement("molybdenum");
		newElement("antimony");
		newElement("magnesium");
		newElement("barium");
		newElement("osmium");
		newElement("ruthenium");
		newElement("rhodium");
		newElement("yttrium");
		newElement("scandium");
		newElement("indium");
		newElement("germanium");
		newElement("selenium");
		newElement("tellurium");
		newElement("samarium");
		newElement("gadolinium");

		ore("magnetite", "oreGtMagnetite", null, "iron", "gold");
		ore("vanadium_magnetite", "oreGtVanadiumMagnetite", null, "iron", "vanadium");
		ore("brown_limonite", "oreGtBrownLimonite", null, "iron", "copper");
		ore("yellow_limonite", "oreGtYellowLimonite", null, "iron", "nickel", "cobalt");
		ore("banded_iron", "oreGtBandedIron", null, "iron");
		ore("pyrite", "oreGtPyrite", null, "iron", "sulfur", "selenium");
		ore("chalcopyrite", "oreGtChalcopyrite", null, "copper", "iron", "cobalt", "cadmium");
		ore("malachite", "oreGtMalachite", null, "copper", "iron");
		ore("tetrahedrite", "oreGtTetrahedrite", null, "copper", "antimony", "zinc");
		ore("cassiterite", "oreGtCassiterite", null, "tin");
		ore("galena", "oreGtGalena", null, "lead", "sulfur", "silver");
		ore("sphalerite", "oreGtSphalerite", null, "zinc", "cadmium", "gallium", "indium");
		ore("garnierite", "oreGtGarnierite", null, "nickel");
		ore("pentlandite", "oreGtPentlandite", null, "nickel", "iron", "sulfur", "cobalt");
		ore("cobaltite", "oreGtCobaltite", null, "cobalt");
		ore("bauxite", "oreGtBauxite", null, "aluminium", "titanium", "gallium");
		ore("ilmenite", "oreGtIlmenite", null, "titanium", "iron", "vanadium", "scandium");
		ore("rutile", "oreGtRutile", null, "titanium");
		ore("scheelite", "oreGtScheelite", null, "tungsten", "manganese", "molybdenum");
		ore("tungstate", "oreGtTungstate", null, "tungsten", "manganese", "silver", "lithium");
		ore("pitchblende", "oreGtPitchblende", null, "uranium", "thorium", "lead");
		ore("uraninite", "oreGtUraninite", null, "uranium", "thorium");
		ore("lepidolite", "oreGtLepidolite", null, "lithium", "caesium");
		ore("spodumene", "oreGtSpodumene", null, "lithium");
		ore("realgar", "oreGtRealgar", null, "arsenic");
		ore("bismuth", "oreGtBismuth", null, "bismuth");
		ore("tantalite", "oreGtTantalite", null, "tantalum", "manganese", "niobium");
		ore("pyrochlore", "oreGtPyrochlore", null, "niobium");
		ore("bastnasite", "oreGtBastnasite", null, "neodymium", "gadolinium", "scandium");
		ore("monazite", "oreGtMonazite", null, "neodymium", "thorium", "samarium", "yttrium");
		ore("neodymium", "oreGtNeodymium", null, "neodymium", "yttrium");
		ore("cerium", "oreGtCerium", null, "cerium", "scandium");
		ore("lazurite", "oreGtLazurite", null, "aluminium");
		ore("sodalite", "oreGtSodalite", null, "aluminium");
		ore("borax", "oreGtBorax", null, null);
		ore("gallium", "oreGtGallium", null, "gallium");
		ore("iridium", "oreGtIridium", null, "iridium", "platinum", "osmium");
		ore("graphite", "oreGtGraphite", null, null);
		ore("stibnite", "oreGtStibnite", null, "antimony");
		ore("molybdenite", "oreGtMolybdenite", null, "molybdenum");
		ore("wulfenite", "oreGtWulfenite", null, "molybdenum");
		ore("powellite", "oreGtPowellite", null, "molybdenum");
		ore("pyrolusite", "oreGtPyrolusite", null, "manganese", "tantalum", "niobium");
		ore("chromite", "oreGtChromite", null, "chromium", "iron", "magnesium");
		ore("cooperite", "oreGtCooperite", null, "platinum", "palladium", "nickel", "iridium");
		ore("magnesite", "oreGtMagnesite", null, "magnesium");
		ore("barite", "oreGtBarite", null, "barium");
		ore("silver", "oreGtSilver", null, "silver", "lead", "sulfur");
		ore("platinum", "oreGtPlatinum", null, "platinum", "nickel", "iridium", "rhodium");
		ore("osmium", "oreGtOsmium", null, "osmium", "iridium", "ruthenium");
		ore("antimony", "oreGtAntimony", null, "antimony", "zinc", "iron");
		ore("molybdenum", "oreGtMolybdenum", null, "molybdenum");
		ore("chromium", "oreGtChromium", null, "chromium", "iron", "magnesium");
		ore("iron", "oreGtIron", null, "iron", "nickel", "tin");
		ore("gold", "oreGtGold", null, "gold", "copper", "nickel");
		ore("redstone", "oreGtRedstone", null, "iron", "neodymium");
		ore("lapis", "oreGtLapis", null, "iron");
		ore("diamond", "oreGtDiamond", null, null);
		ore("emerald", "oreGtEmerald", null, "beryllium");
		ore("naquadah", "oreGtNaquadah", null, null);
		ore("naquadah_enriched", "oreGtNaquadahEnriched", null, null);
		ore("quartzite", "oreGtQuartzite", null, null);
		ore("rock_salt", "oreGtRockSalt", null, null);
		ore("salt", "oreGtSalt", null, null);
		ore("ruby", "oreGtRuby", null, "chromium");
		ore("soapstone", "oreGtSoapstone", null, "magnesium");
		ore("talc", "oreGtTalc", null, "magnesium");
		ore("glauconite", "oreGtGlauconite", null, "magnesium", "iron");
		ore("almandine", "oreGtAlmandine", null, "aluminium");
		ore("pyrope", "oreGtPyrope", null, "aluminium", "magnesium");
		ore("sapphire", "oreGtSapphire", null, "aluminium");
		ore("green_sapphire", "oreGtGreenSapphire", null, "aluminium");
		ore("grossular", "oreGtGrossular", null, "aluminium");
		ore("spessartine", "oreGtSpessartine", null, "aluminium", "manganese");
		ore("certus_quartz", "oreGtCertusQuartz", null, null);
		ore("bentonite", "oreGtBentonite", null, "magnesium");
		ore("olivine", "oreGtOlivine", null, "magnesium");
		ore("apatite", "oreGtApatite", null, null);
		ore("tricalcium_phosphate", "oreGtTricalciumPhosphate", null, null);
		ore("calcite", "oreGtCalcite", null, null, "copper");
		ore("oilsands", "oreGtOilsands", null, null);
		ore("neutronium", "oreGtNeutronium", null, null);
		ore("adamantium", "oreGtAdamantium", null, null);
		ore("infused_water", "oreGtInfusedWater", null, null);
		ore("infused_fire", "oreGtInfusedFire", null, null);
		ore("amber", "oreGtAmber", null, null);
		ore("infused_earth", "oreGtInfusedEarth", null, null);
		ore("infused_air", "oreGtInfusedAir", null, null);
		ore("infused_entropy", "oreGtInfusedEntropy", null, null);
		ore("infused_order", "oreGtInfusedOrder", null, null);
		ore("vermiculite", "oreGtVermiculite", null, "iron", "magnesium");
		ore("alunite", "oreGtAlunite", null, "aluminium");
		ore("uvarovite", "oreGtUvarovite", null, "chromium");
		ore("perlite", "oreGtPerlite", null, null);
		ore("basaltic_mineral_sand", "oreGtBasalticMineralSand", null, "iron");
		ore("granitic_mineral_sand", "oreGtGraniticMineralSand", null, "iron");
		ore("fullers_earth", "oreGtFullersEarth", null, "magnesium");
		ore("gypsum", "oreGtGypsum", null, "sulfur");
		ore("cassiterite_sand", "oreGtCassiteriteSand", null, "tin");
		ore("garnet_sand", "oreGtGarnetSand", null, null);
		ore("diatomite", "oreGtDiatomite", null, null);
		ore("kaolinite", "oreGtKaolinite", null, "aluminium");
		ore("zeolite", "oreGtZeolite", null, "aluminium");
		ore("glauconite_sand", "oreGtGlauconiteSand", null, "magnesium", "iron");
		ore("kyanite", "oreGtKyanite", null, "aluminium");
		ore("mica", "oreGtMica", null, "aluminium");
		ore("pollucite", "oreGtPollucite", null, "caesium");
		ore("dolomite", "oreGtDolomite", null, "magnesium");
		ore("wollastonite", "oreGtWollastonite", null, null);
		ore("trona", "oreGtTrona", null, null);
		ore("andradite", "oreGtAndradite", null, "iron");
		ore("mithril", "oreGtMithril", null, "platinum");
		ore("electrotine", "oreGtElectrotine", null, null);
		ore("desh", "oreGtDesh", null, null);
		ore("draconium", "oreGtDraconium", null, null);
		ore("jade", "oreGtJade", null, "aluminium");
		ore("vinteum", "oreGtVinteum", null, null);
		ore("quantium", "oreGtQuantium", null, null);
		ore("amethyst", "oreGtAmethyst", null, "iron");
		ore("ardite", "oreGtArdite", null, null);
		ore("callisto_ice", "oreGtCallistoIce", null, null);
		ore("topaz", "oreGtTopaz", null, "aluminium");
		ore("blue_topaz", "oreGtBlueTopaz", null, "aluminium");
		ore("alduorite", "oreGtAlduorite", null, null);
		ore("mytryl", "oreGtMytryl", null, null, "zinc");
		ore("jasper", "oreGtJasper", null, null);
		ore("ceruclase", "oreGtCeruclase", null, null);
		ore("vulcanite", "oreGtVulcanite", null, null);
		ore("ledox", "oreGtLedox", null, null);
		ore("opal", "oreGtOpal", null, null);
		ore("orichalcum", "oreGtOrichalcum", null, null);
		ore("rubracium", "oreGtRubracium", null, null);
		ore("oriharukon", "oreGtOriharukon", null, null);
		ore("tanzanite", "oreGtTanzanite", null, "aluminium");
		ore("vyroxeres", "oreGtVyroxeres", null, null);
		ore("mirabilite", "oreGtMirabilite", null, "sulfur");
		ore("black_plutonium", "oreGtBlackPlutonium", null, null);
		ore("garnet_red", "oreGtGarnetRed", null, null);
		ore("garnet_yellow", "oreGtGarnetYellow", null, null);
		ore("infused_gold", "oreGtInfusedGold", null, null, "gold");
		ore("yttrium", "oreGtYttrium", null, null);
		ore("silicon", "oreGtSilicon", null, null);
		ore("deep_iron", "oreGtDeepIron", null, "iron");
		ore("shadow_iron", "oreGtShadowIron", null, "iron");
		ore("plutonium241", "oreGtPlutonium241", null, null);
		ore("uranium235", "oreGtUranium235", null, null);
		ore("vanadium", "oreGtVanadium", null, null);
		ore("nether_star", "oreGtNetherStar", null, null);
		ore("chrysotile", "oreGtChrysotile", null, null, "magnesium");
		ore("caesium", "oreGtCaesium", null, null);
		ore("manganese", "oreGtManganese", null, null, "chromium", "iron");
		ore("samarium", "oreGtSamarium", null, null);
		ore("tartarite", "oreGtTartarite", null, null);
		ore("meteoric_iron", "oreGtMeteoricIron", null, null, "iron", "nickel", "iridium");
		ore("cryolite", "oreGtCryolite", null, "aluminium");
		ore("certus_quartz_charged", "oreGtCertusQuartzCharged", null, null);
		ore("quartz_sand", "oreGtQuartzSand", null, null);
		ore("infinity_catalyst", "oreGtInfinityCatalyst", null, null);
		ore("bedrockium", "oreGtBedrockium", null, null);
		ore("cosmic_neutronium", "oreGtCosmicNeutronium", null, null);
		ore("dilithium", "oreGtDilithium", null, null);
		ore("mysterious_crystal", "oreGtMysteriousCrystal", null, null);
		ore("naquadria", "oreGtNaquadria", null, null);
		ore("trinium", "oreGtTrinium", null, null);
		ore("draconium_awakened", "oreGtDraconiumAwakened", null, null);
		ore("tengam_raw", "oreGtTengamRaw", null, null);
		ore("nitrogen", "oreGtNitrogen", null, null);
		ore("ammonia", "oreGtAmmonia", null, null);
		ore("hydrogen", "oreGtHydrogen", null, null);
		ore("methane", "oreGtMethane", null, null);
		ore("carbon", "oreGtCarbon", null, null);
		ore("carbon_dioxide", "oreGtCarbonDioxide", null, null);
		ore("oxygen", "oreGtOxygen", null, null);
		ore("sulfur_dioxide", "oreGtSulfurDioxide", null, "sulfur");
		ore("agardite_cd", "oreGtAgarditeCd", null, "cadmium");
		ore("agardite_la", "oreGtAgarditeLa", null, "lanthanum");
		ore("demicheleite_br", "oreGtDemicheleiteBr", null, "bismuth");
		ore("irarsite", "oreGtIrarsite", null, "iridium");
		ore("agardite_nd", "oreGtAgarditeNd", null, "neodymium");
		ore("agardite_y", "oreGtAgarditeY", null, "copper");
		ore("kashinite", "oreGtKashinite", null, "iridium");
		ore("cerite", "oreGtCerite", null, "cerium");
		ore("nichromite", "oreGtNichromite", null, "nickel");
		ore("xenotime", "oreGtXenotime", null, null);
		ore("hibonite", "oreGtHibonite", null, "cerium");
		ore("geikielite", "oreGtGeikielite", null, "magnesium");
		ore("gadolinite_ce", "oreGtGadoliniteCe", null, "cerium");
		ore("yttrialite", "oreGtYttrialite", null, "thorium");
		ore("zirconilite", "oreGtZirconilite", null, "titanium");
		ore("zirkelite", "oreGtZirkelite", null, "thorium");
		ore("crocroite", "oreGtCrocroite", null, "lead");
		ore("honeaite", "oreGtHoneaite", null, "gold");
		ore("miessiite", "oreGtMiessiite", null, "palladium");
		ore("samarskite_y", "oreGtSamarskiteY", null, "iron");
		ore("samarskite_yb", "oreGtSamarskiteYb", null, "iron");
		ore("titanite", "oreGtTitanite", null, "titanium");
		ore("zimbabweite", "oreGtZimbabweite", null, "lead");
		ore("zircon", "oreGtZircon", null, null);
		ore("florencite", "oreGtFlorencite", null, "aluminium");
		ore("lanthanite_ce", "oreGtLanthaniteCe", null, "cerium");
		ore("lafossaite", "oreGtLafossaite", null, null);
		ore("yttrocerite", "oreGtYttrocerite", null, "cerium");
		ore("lanthanite_la", "oreGtLanthaniteLa", null, "lanthanum");
		ore("radiobarite", "oreGtRadiobarite", null, "barium");
		ore("alburnite", "oreGtAlburnite", null, "gold");
		ore("perroudite", "oreGtPerroudite", null, "sulfur");
		ore("fluorcaphite", "oreGtFluorcaphite", null, "cerium");
		ore("gadolinite_y", "oreGtGadoliniteY", null, "cerium");
		ore("lepersonnite", "oreGtLepersonnite", null, "uranium");
		ore("lautarite", "oreGtLautarite", null, null);
		ore("polycrase", "oreGtPolycrase", null, "cerium");
		ore("runite", "oreGtRunite", null, null);
		ore("bismutite", "oreGtBismutite", null, null);
		ore("olenit", "oreGtOlenit", null, null);
		ore("fluorbuergerit", "oreGtFluorbuergerit", null, null);
		ore("chromoaluminopovondrait", "oreGtChromoaluminopovondrait", null, null);
		ore("vanadiooxydravit", "oreGtVanadiooxydravit", null, null);
		ore("arsenopyrite", "oreGtArsenopyrite", null, null);
		ore("ferberite", "oreGtFerberite", null, null);
		ore("loellingit", "oreGtLoellingit", null, null);
		ore("roquesit", "oreGtRoquesit", null, null);
		ore("huebnerit", "oreGtHuebnerit", null, null);
		ore("djurleit", "oreGtDjurleit", null, null);
		ore("bornite", "oreGtBornite", null, null);
		ore("wittichenit", "oreGtWittichenit", null, null);
		ore("forsterit", "oreGtForsterit", null, null);
		ore("fayalit", "oreGtFayalit", null, null);
		ore("descloizitecuvo4", "oreGtDescloizitecuvo4", null, null);
		ore("descloiziteznvo4", "oreGtDescloiziteznvo4", null, null);
		ore("hedenbergit", "oreGtHedenbergit", null, null);
		ore("fuchsital", "oreGtFuchsital", null, null);
		ore("redzircon", "oreGtRedzircon", null, null);
		ore("fuchsitcr", "oreGtFuchsitcr", null, null);
		ore("tiberium", "oreGtTiberium", null, null);
		ore("bartimaeusnek", "oreGtBartimaeusnek", null, null);
		ore("prasiolite", "oreGtPrasiolite", null, null);
		ore("spinel", "oreGtSpinel", null, "magnesium");
		ore("firestone", "oreGtFirestone", null, null);
		ore("infinity", "oreGtInfinity", null, null);
		ore("copper", "oreNativeCopper", () -> ModBlocks.ore_copper, "copper", "cobalt", "gold", "nickel");
		ore("tin", "oreNativeTin", () -> ModBlocks.ore_tin, "tin", "iron", "zinc");
		ore("lead", "oreNativeLead", () -> ModBlocks.ore_lead, "lead", "silver", "sulfur");
		ore("zinc", "oreNativeZinc", () -> ModBlocks.ore_zinc, "zinc", "tin", "gallium");
		ore("nickel", "oreNativeNickel", () -> ModBlocks.ore_nickel, "nickel", "cobalt", "platinum", "iron");
		ore("aluminium", "oreNativeAluminium", () -> ModBlocks.ore_aluminium, "aluminium");
		ore("titanium", "oreNativeTitanium", () -> ModBlocks.ore_titanium, "titanium");
		ore("tungsten", "oreNativeTungsten", () -> ModBlocks.ore_tungsten, "tungsten", "manganese", "molybdenum");
		ore("uranium", "oreNativeUranium", () -> ModBlocks.ore_uranium, "uranium", "lead", "thorium");
		ore("thorium", "oreNativeThorium", () -> ModBlocks.ore_thorium, "thorium", "uranium", "lead");
		ore("lithium", "oreNativeLithium", () -> ModBlocks.ore_lithium, "lithium");
		ore("beryllium", "oreNativeBeryllium", () -> ModBlocks.ore_beryllium, "beryllium");
		ore("niobium", "oreNativeNiobium", () -> ModBlocks.ore_niobium, "niobium");
		ore("cobalt", "oreNativeCobalt", () -> ModBlocks.ore_cobalt, "cobalt");
		ore("cadmium", "oreNativeCadmium", () -> ModBlocks.ore_cadmium, "cadmium");
		ore("lanthanum", "oreNativeLanthanum", () -> ModBlocks.ore_lanthanium, "lanthanum");
		ore("arsenic", "oreNativeArsenic", () -> ModBlocks.ore_arsenic, "arsenic");

		finalOutput("redstone", () -> new ItemStack(Items.redstone, 2));
		finalOutput("lapis", () -> new ItemStack(Items.dye, 3, 4));
		finalOutput("diamond", () -> new ItemStack(Items.diamond, 1));
		finalOutput("emerald", () -> new ItemStack(Items.emerald, 1));

		raw = stage("raw", "rawOre", oreKeys(o -> o.hasBlock));
		dust = stage("dust", "dust", oreKeys(o -> o.main == null && !FINAL_OUTPUT.containsKey(o.key)));
		crushed = stage("crushed", "crushed", oreKeys(o -> true));
		purified = stage("purified", "crushedPurified", oreKeys(o -> true));
		centrifuged = stage("centrifuged", "crushedCentrifuged", oreKeys(o -> true));
		ingot = stage("ingot", "ingot", elementKeys(e -> e.isNew));
		powder = stage("powder", "dust", elementKeys(e -> e.powder == null));
		crystal = stage("crystal", "crystal", elementKeys(e -> e.crystal == null));
		small = stage("small", "dustSmall", elementKeys(e -> true));
		tiny = stage("tiny", "dustTiny", elementKeys(e -> true));

		crushed.setWashedInto(purified);
	}

	/** An element NTM already has items for; a missing powder or crystal gets one here. */
	private static void element(String key, Supplier<Item> ingot, Supplier<Item> powder, Supplier<Item> crystal) {
		add(new Element(key, ELEMENTS.size(), false, ingot, powder, crystal));
	}

	private static void newElement(String key) {
		add(new Element(key, ELEMENTS.size(), true, null, null, null));
	}

	private static void add(Element element) {
		ELEMENTS.add(element);
		ELEMENT_BY_KEY.put(element.key, element);
	}

	/** @param block the NTM ore block this stands for, or null if the oredict name is already registered to the ore */
	private static void ore(String key, String input, Supplier<Block> block, String main, String... byproducts) {
		if(block != null) OreDictionary.registerOre(input, new ItemStack(block.get(), 1, OreDictionary.WILDCARD_VALUE));
		Element[] extra = new Element[byproducts.length];
		for(int i = 0; i < extra.length; i++) extra[i] = ELEMENT_BY_KEY.get(byproducts[i]);
		OreType type = new OreType(key, ORES.size(), input, block == null, main == null ? null : ELEMENT_BY_KEY.get(main), extra);
		ORES.add(type);
		ORE_BY_KEY.put(key, type);
	}

	/** An ore without an NTM element ends as this vanilla item instead of a dust. */
	private static void finalOutput(String key, Supplier<ItemStack> output) {
		FINAL_OUTPUT.put(key, output);
	}

	private static String[] oreKeys(Predicate<OreType> wanted) {
		String[] keys = new String[ORES.size()];
		for(OreType ore : ORES) {
			if(wanted.test(ore)) keys[ore.index] = ore.key;
		}
		return keys;
	}

	private static String[] elementKeys(Predicate<Element> wanted) {
		String[] keys = new String[ELEMENTS.size()];
		for(Element element : ELEMENTS) {
			if(wanted.test(element)) keys[element.index] = element.key;
		}
		return keys;
	}

	private static ItemGtMaterial stage(String name, String oreDictPrefix, String[] keys) {
		ItemGtMaterial item = new ItemGtMaterial(name, keys);
		GameRegistry.registerItem(item, "gt_" + name);
		for(int meta = 0; meta < keys.length; meta++) {
			if(keys[meta] != null) OreDictionary.registerOre(oreDictPrefix + camel(keys[meta]), new ItemStack(item, 1, meta));
		}
		return item;
	}

	private static String camel(String key) {
		StringBuilder name = new StringBuilder();
		for(String word : key.split("_")) name.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
		return name.toString();
	}

	private static ItemStack stack(Supplier<Item> existing, ItemGtMaterial created, Element element, int amount) {
		return existing != null ? new ItemStack(existing.get(), amount) : new ItemStack(created, amount, element.index);
	}

	private static ItemStack small(Element element, int amount) {
		return new ItemStack(small, amount, element.index);
	}

	private static ItemStack tiny(Element element, int amount) {
		return new ItemStack(tiny, amount, element.index);
	}

	private static ItemStack powder(Element element, int amount) {
		return stack(element.powder, powder, element, amount);
	}

	private static ItemStack ingot(Element element, int amount) {
		return stack(element.ingot, ingot, element, amount);
	}

	private static ItemStack crystal(Element element, int amount) {
		return stack(element.crystal, crystal, element, amount);
	}

	/** Raw ore, what a GT ore block drops. Null if the ore has no raw form. */
	public static ItemStack raw(String oreKey, int amount) {
		OreType ore = ORE_BY_KEY.get(oreKey);
		return ore != null && ore.hasBlock ? new ItemStack(raw, amount, ore.index) : null;
	}

	/** Crushed ore, what a small ore drops. Null if the ore has no processing chain. */
	public static ItemStack crushed(String oreKey, int amount) {
		OreType ore = ORE_BY_KEY.get(oreKey);
		return ore != null ? new ItemStack(crushed, amount, ore.index) : null;
	}

	/** The ingot an ore smelts into, or null if its element has none. */
	public static ItemStack smeltedIngot(String oreKey) {
		OreType ore = ORE_BY_KEY.get(oreKey);
		return ore != null && hasIngot(ore.main) ? ingot(ore.main, 1) : null;
	}

	private static boolean hasIngot(Element element) {
		return element != null && (element.isNew || element.ingot != null);
	}

	/** Ingot of one of the new elements, for the ore blocks that smelt into them. */
	public static ItemStack ingot(String key, int amount) {
		return ingot(ELEMENT_BY_KEY.get(key), amount);
	}

	public static void registerRockMill(GenericRecipes<GenericRecipe> recipes) {
		for(OreType ore : ORES) {
			recipes.register(crushing(recipes, "rock.gt_" + ore.key, new OreDictStack(ore.input), ore));
			if(ore.hasBlock) recipes.register(crushing(recipes, "rock.gt_raw_" + ore.key, new ComparableStack(new ItemStack(raw, 1, ore.index)), ore));
		}
	}

	private static GenericRecipe crushing(GenericRecipes<GenericRecipe> recipes, String name, AStack input, OreType ore) {
		GenericRecipe recipe = new GenericRecipe(name).setup(200, 25).inputItems(input).inputFluids(new FluidStack(Fluids.WATER, 250));
		ItemStack crushedOre = new ItemStack(crushed, 2, ore.index);
		if(ore.byproducts.length > 0) {
			recipe.outputItems(new ChanceOutput(crushedOre), new ChanceOutput(tiny(ore.byproducts[0], 1), ROCK_MILL_BYPRODUCT_CHANCE));
		} else {
			recipe.outputItems(new ChanceOutput(crushedOre));
		}
		return recipe.setIconToFirstIngredient().setGroup(GROUP_CRUSHING, recipes);
	}

	public static void registerCentrifuge() {
		for(OreType ore : ORES) {
			ItemStack out = new ItemStack(centrifuged, 1, ore.index);
			ItemStack[] outputs = ore.byproducts.length > 1 ? new ItemStack[] {out, tiny(ore.byproducts[1], 1)} : new ItemStack[] {out};
			CentrifugeRecipes.recipes.put(new ComparableStack(new ItemStack(purified, 1, ore.index)), outputs);
		}
	}

	/** The same washing the cauldron does, for the Ore Acidizer. */
	public static void registerAcidizer() {
		for(OreType ore : ORES) {
			CrystallizerRecipes.registerRecipe(
					new ComparableStack(new ItemStack(crushed, 1, ore.index)),
					new CrystallizerRecipe(new ItemStack(purified, 1, ore.index), ACIDIZER_WASH_TIME),
					new FluidStack(Fluids.WATER, ACIDIZER_WASH_WATER));
		}
	}

	/** Cauldron washing recipes, for the NEI page. */
	public static List<Pair<Object, Object>> washingRecipes() {
		List<Pair<Object, Object>> recipes = new ArrayList<>();
		for(OreType ore : ORES) {
			recipes.add(new Pair<Object, Object>(new ItemStack(crushed, 1, ore.index), new ItemStack(purified, 1, ore.index)));
		}
		return recipes;
	}

	public static void registerChemicalPlant(GenericRecipes<GenericRecipe> recipes) {
		for(OreType ore : ORES) {
			if(ore.main == null) continue;
			GenericRecipe recipe = new GenericRecipe("chem.gt_" + ore.key).setup(100, 100)
					.inputItems(new ComparableStack(new ItemStack(centrifuged, 1, ore.index)))
					.inputFluids(new FluidStack(Fluids.SULFURIC_ACID, 50));
			ItemStack crystals = crystal(ore.main, 1);
			if(ore.byproducts.length > 2) {
				recipe.outputItems(new ChanceOutput(crystals), new ChanceOutput(tiny(ore.byproducts[2], 1), BATH_BYPRODUCT_CHANCE));
			} else {
				recipe.outputItems(new ChanceOutput(crystals));
			}
			recipes.register(recipe.setIconToFirstIngredient().setGroup(GROUP_BATH, recipes));
		}
	}

	public static void registerShredder() {
		for(Element element : ELEMENTS) {
			if(element.crystal == null) ShredderRecipes.setRecipe(new ItemStack(crystal, 1, element.index), powder(element, 2));
		}
		for(OreType ore : ORES) {
			if(ore.main != null) continue;
			Supplier<ItemStack> output = FINAL_OUTPUT.get(ore.key);
			ShredderRecipes.setRecipe(new ItemStack(centrifuged, 1, ore.index), output != null ? output.get() : new ItemStack(dust, 2, ore.index));
		}
	}

	/** Needs the items to exist, so it runs from the smelting recipes. */
	public static void registerRecipes() {
		for(Element element : ELEMENTS) {
			ItemStack powderOne = powder(element, 1);
			if((element.isNew || element.ingot != null) && FurnaceRecipes.smelting().getSmeltingResult(powderOne) == null) {
				GameRegistry.addSmelting(powderOne, ingot(element, 1), 0.5F);
			}
			addPowderSplit(element, tiny(element, 1), TINY_PER_POWDER);
			addPowderSplit(element, small(element, 1), SMALL_PER_POWDER);
		}
		for(OreType ore : ORES) {
			Supplier<ItemStack> output = FINAL_OUTPUT.get(ore.key);
			ItemStack smelted = output != null ? output.get() : hasIngot(ore.main) ? ingot(ore.main, 1) : null;
			if(smelted == null) continue;
			smelted.stackSize = 1;
			for(ItemGtMaterial stage : new ItemGtMaterial[] {raw, crushed, purified, centrifuged}) {
				if(stage != raw || ore.hasBlock) GameRegistry.addSmelting(new ItemStack(stage, 1, ore.index), smelted.copy(), 0.5F);
			}
		}
	}

	/** One powder splits into several smaller piles, and the piles combine back. */
	private static void addPowderSplit(Element element, ItemStack pile, int count) {
		Object[] piles = new Object[count];
		for(int i = 0; i < count; i++) piles[i] = pile;
		GameRegistry.addShapelessRecipe(powder(element, 1), piles);
		ItemStack split = pile.copy();
		split.stackSize = count;
		GameRegistry.addShapelessRecipe(split, powder(element, 1));
	}
}
