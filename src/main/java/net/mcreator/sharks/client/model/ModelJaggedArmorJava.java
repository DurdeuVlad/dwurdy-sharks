package net.mcreator.sharks.client.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;

/** Humanoid armour layers with the shark fins on the head and the back. */
public final class ModelJaggedArmorJava {
   public static final ModelLayerLocation HELMET = layer("helmet");
   public static final ModelLayerLocation CHESTPLATE = layer("chestplate");

   private ModelJaggedArmorJava() {
   }

   private static ModelLayerLocation layer(String name) {
      return new ModelLayerLocation(Identifier.fromNamespaceAndPath("dwurdysharks", "model_jagged_armor_java"), name);
   }

   public static LayerDefinition createHelmet() {
      MeshDefinition mesh = emptyHumanoid();
      mesh.getRoot().getChild("head").addOrReplaceChild(
         "helmet",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(1.0F))
            .texOffs(24, -13)
            .addBox(0.0F, -12.0F, -5.0F, 0.0F, 8.0F, 13.0F, CubeDeformation.NONE),
         PartPose.ZERO
      );
      return LayerDefinition.create(mesh, 64, 32);
   }

   public static LayerDefinition createChestplate() {
      MeshDefinition mesh = emptyHumanoid();
      PartDefinition root = mesh.getRoot();
      PartDefinition chest = root.getChild("body").addOrReplaceChild(
         "chest",
         CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(1.01F)),
         PartPose.ZERO
      );
      chest.addOrReplaceChild(
         "back_fin",
         CubeListBuilder.create().texOffs(24, -13).addBox(0.0F, -6.0F, -25.0F, 0.0F, 3.0F, 13.0F, CubeDeformation.NONE),
         PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, -1.5708F, 0.0F, 0.0F)
      );
      root.getChild("left_arm").addOrReplaceChild(
         "left_sleeve",
         CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(1.0F)),
         PartPose.offset(1.0F, 0.0F, 0.0F)
      );
      root.getChild("right_arm").addOrReplaceChild(
         "right_sleeve",
         CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(1.0F)),
         PartPose.offset(-1.0F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(mesh, 64, 32);
   }

   /** The joints of the vanilla model without its boxes, so the armour follows every pose. */
   private static MeshDefinition emptyHumanoid() {
      MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
      mesh.getRoot().clearRecursively();
      return mesh;
   }
}
