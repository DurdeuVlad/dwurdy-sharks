package com.dwurdy.sharks.client.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;

/** The shapes that are built from boxes in code: the two homing shots and the jagged armour. The animals come from files. */
public final class ModelShapes {
   public static final ModelLayerLocation SEEKING_ARROW = layer("model_seeking_arrow", "main");
   public static final ModelLayerLocation SEEKER_SHARK = layer("modelunknown", "main");
   public static final ModelLayerLocation JAGGED_HELMET = layer("model_jagged_armor_java", "helmet");
   public static final ModelLayerLocation JAGGED_CHESTPLATE = layer("model_jagged_armor_java", "chestplate");

   private ModelShapes() {
   }

   private static ModelLayerLocation layer(String name, String layer) {
      return new ModelLayerLocation(Identifier.fromNamespaceAndPath("dwurdysharks", name), layer);
   }

   private static CubeListBuilder box(int u, int v, float x, float y, float z, float width, float height, float depth) {
      return CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, width, height, depth);
   }

   /** A shaft with two flat heads that cross each other. */
   public static LayerDefinition seekingArrow() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      root.addOrReplaceChild("shaft", box(0, 0, -0.5F, -1.0F, -0.5F, 1.0F, 25.0F, 1.0F), PartPose.ZERO);
      root.addOrReplaceChild("head", box(4, 0, -1.5F, -5.0F, 0.0F, 3.0F, 4.0F, 0.0F)
         .texOffs(10, 4).addBox(-0.5F, -7.0F, 0.0F, 1.0F, 2.0F, 0.0F)
         .texOffs(4, 8).addBox(-2.5F, -3.0F, 0.0F, 1.0F, 4.0F, 0.0F)
         .texOffs(6, 8).addBox(1.5F, -3.0F, 0.0F, 1.0F, 4.0F, 0.0F), PartPose.ZERO);
      root.addOrReplaceChild("crossed_head", box(4, 4, -1.5F, -5.0F, 0.0F, 3.0F, 4.0F, 0.0F)
         .texOffs(10, 6).addBox(-0.5F, -7.0F, 0.0F, 1.0F, 2.0F, 0.0F)
         .texOffs(8, 8).addBox(-2.5F, -3.0F, 0.0F, 1.0F, 4.0F, 0.0F)
         .texOffs(10, 0).addBox(1.5F, -3.0F, 0.0F, 1.0F, 4.0F, 0.0F), PartPose.rotation(0.0F, -1.5708F, 0.0F));
      return LayerDefinition.create(mesh, 32, 32);
   }

   /** A small shark, laid along the way it flies. */
   public static LayerDefinition seekerShark() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition shark = mesh.getRoot().addOrReplaceChild("shark", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -15.0F, 0.0F, 0.0F, 1.5708F, 1.5708F));

      shark.addOrReplaceChild("skull", box(36, 29, -3.5F, -2.25F, -9.0F, 7.0F, 5.0F, 11.0F), PartPose.offset(0.0F, -1.0F, 9.0F));
      shark.addOrReplaceChild("teeth", box(0, 58, -2.46F, -2.0F, -9.0F, 5.0F, 1.0F, 7.0F), PartPose.offset(0.0F, 2.0F, 12.0F));
      shark.addOrReplaceChild("jaw", box(36, 45, -2.5F, -1.0F, -6.0F, 5.0F, 2.0F, 9.0F)
         .texOffs(58, 17).addBox(-2.5F, -2.0F, -6.0F, 5.0F, 1.0F, 6.0F), PartPose.offset(0.0F, 2.0F, 9.0F));

      shark.addOrReplaceChild("chest", box(0, 0, -4.5F, -5.0F, 0.0F, 9.0F, 9.0F, 20.0F), PartPose.offset(0.0F, 0.0F, 9.0F));
      shark.addOrReplaceChild("belly", box(0, 29, -3.5F, -3.25F, -1.0F, 7.0F, 6.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 29.0F));
      shark.addOrReplaceChild("tail", box(0, 46, -2.0F, -1.9F, -1.0F, 4.0F, 3.9F, 9.0F), PartPose.offset(0.0F, 0.0F, 39.0F));

      fin(shark, "tail_fin", PartPose.offsetAndRotation(0.0F, 0.0F, 47.0F, -0.2182F, 0.0F, 0.0F), box(58, 6, -0.5F, 13.69F, -1.4F, 1.0F, 3.0F, 8.0F)
         .texOffs(26, 62).addBox(-0.5F, 3.69F, -1.4F, 1.0F, 10.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -12.0631F, 7.4455F, -0.6109F, 0.0F, 0.0F));
      fin(shark, "back_fin", PartPose.offsetAndRotation(0.0F, -5.0F, 24.0F, -0.1745F, 0.0F, 0.0F), box(58, 56, -0.5F, 16.0F, -22.7F, 1.0F, 9.0F, 5.0F),
         PartPose.offsetAndRotation(0.0F, -9.0F, 31.0F, -0.5236F, 0.0F, 0.0F));
      fin(shark, "second_back_fin", PartPose.offsetAndRotation(0.0F, -4.0F, 39.0F, 0.1309F, 0.0F, 0.0F), box(64, 45, -0.5F, 18.0F, -6.0F, 1.0F, 7.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, -10.0F, 20.0F, -0.829F, 0.0F, 0.0F));
      shark.addOrReplaceChild("belly_fin", box(0, 66, -0.5F, 22.0F, -3.0F, 1.0F, 3.0F, 5.0F),
         PartPose.offsetAndRotation(0.0F, -14.0F, 59.0F, -0.7854F, 0.0F, 0.0F));

      shark.addOrReplaceChild("right_fin", box(26, 56, -12.0F, 1.0F, 4.0F, 11.0F, 1.0F, 5.0F),
         PartPose.offsetAndRotation(-6.0F, 2.0F, 13.0F, 0.0061F, 0.5126F, -0.3697F));
      shark.addOrReplaceChild("left_fin", box(58, 0, 1.0F, 1.0F, 4.0F, 11.0F, 1.0F, 5.0F),
         PartPose.offsetAndRotation(6.0F, 2.0F, 13.0F, 0.0061F, -0.5126F, 0.3697F));
      shark.addOrReplaceChild("right_rear_fin", box(58, 24, -8.0F, 0.0F, 6.0F, 5.0F, 1.0F, 4.0F),
         PartPose.offsetAndRotation(-3.0F, 2.0F, 26.0F, -0.004F, 0.4583F, -0.745F));
      shark.addOrReplaceChild("left_rear_fin", box(36, 62, 3.0F, 0.0F, 6.0F, 5.0F, 1.0F, 4.0F),
         PartPose.offsetAndRotation(3.0F, 2.0F, 26.0F, -0.004F, -0.4583F, 0.745F));
      return LayerDefinition.create(mesh, 128, 128);
   }

   /** The fins along the back sit on a joint that is tilted itself. */
   private static void fin(PartDefinition shark, String name, PartPose joint, CubeListBuilder boxes, PartPose pose) {
      shark.addOrReplaceChild(name, CubeListBuilder.create(), joint).addOrReplaceChild(name, boxes, pose);
   }

   /** A helmet with a row of teeth. */
   public static LayerDefinition jaggedHelmet() {
      MeshDefinition mesh = joints();
      mesh.getRoot().getChild("head").addOrReplaceChild("helmet", CubeListBuilder.create()
         .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(1.0F))
         .texOffs(24, -13).addBox(0.0F, -12.0F, -5.0F, 0.0F, 8.0F, 13.0F), PartPose.ZERO);
      return LayerDefinition.create(mesh, 64, 32);
   }

   /** A chestplate with a row of teeth down the back. */
   public static LayerDefinition jaggedChestplate() {
      MeshDefinition mesh = joints();
      PartDefinition root = mesh.getRoot();
      CubeDeformation loose = new CubeDeformation(1.0F);
      root.getChild("body").addOrReplaceChild("chest", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(1.01F)), PartPose.ZERO)
         .addOrReplaceChild("teeth", box(24, -13, 0.0F, -6.0F, -25.0F, 0.0F, 3.0F, 13.0F), PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
      root.getChild("left_arm").addOrReplaceChild("left_sleeve",
         CubeListBuilder.create().texOffs(40, 16).mirror().addBox(0.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, loose), PartPose.ZERO);
      root.getChild("right_arm").addOrReplaceChild("right_sleeve",
         CubeListBuilder.create().texOffs(40, 16).addBox(-4.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, loose), PartPose.ZERO);
      return LayerDefinition.create(mesh, 64, 32);
   }

   /** The joints of Minecraft's own model without its boxes, so the armour follows every pose. */
   private static MeshDefinition joints() {
      MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
      mesh.getRoot().clearRecursively();
      return mesh;
   }
}
