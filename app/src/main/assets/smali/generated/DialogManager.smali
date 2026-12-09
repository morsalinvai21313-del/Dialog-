.class public final Lcom/anonymous/dialoge/makare/generated/DialogManager;
.super Ljava/lang/Object;
.source "DialogManager.java"


# direct methods
.method public constructor <init>()V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static show(Landroid/content/Context;)Landroid/app/Dialog;
    .locals 1
    .param p0, "context"

    invoke-static {p0}, Lcom/anonymous/dialoge/makare/generated/CustomDialog;->createAndShow(Landroid/content/Context;)Landroid/app/Dialog;

    move-result-object v0

    return-object v0
.end method
