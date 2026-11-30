#!/usr/bin/env python3
"""Turns an upstream Telegram Android checkout (13.3.1) into Spoongram.

Usage: python3 apply.py <path-to-telegram-source> <path-to-overlay>

Every edit is an exact-text replacement that must match exactly once,
so if upstream changes, the script fails loudly instead of silently skipping.
"""
import os
import shutil
import sys

src = os.path.abspath(sys.argv[1])
overlay = os.path.abspath(sys.argv[2])

FQN = "org.telegram.utils.settings.SpoonSettings"


def edit(rel, old, new):
    path = os.path.join(src, rel)
    with open(path, encoding="utf-8") as f:
        text = f.read()
    count = text.count(old)
    if count != 1:
        sys.exit(f"[apply] {rel}: expected 1 match, found {count} for:\n{old[:160]}")
    with open(path, "w", encoding="utf-8") as f:
        f.write(text.replace(old, new))
    print(f"[apply] patched {rel}")


# 1. New files (settings storage + settings screen)
for root, _, files in os.walk(overlay):
    for name in files:
        full = os.path.join(root, name)
        dest = os.path.join(src, os.path.relpath(full, overlay))
        os.makedirs(os.path.dirname(dest), exist_ok=True)
        shutil.copyfile(full, dest)
        print(f"[apply] added {os.path.relpath(dest, src)}")

# 2. Name and package
edit("gradle.properties", "APP_PACKAGE=org.telegram.messenger", "APP_PACKAGE=org.spoongram.messenger")
edit("TMessagesProj/src/main/res/values/strings.xml",
     '<string name="AppName">Telegram</string>', '<string name="AppName">Spoongram</string>')
# google-services.json only knows the official package name, so the plugin would fail the build
edit("TMessagesProj_App/build.gradle", "apply plugin: 'com.google.gms.google-services'", "// google-services removed for Spoongram")

# 3. Optional own API credentials (from my.telegram.org), passed through env by the workflow
api_id = os.environ.get("TG_API_ID", "").strip()
api_hash = os.environ.get("TG_API_HASH", "").strip()
if api_id and api_hash:
    bv = "TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java"
    edit(bv, "public static int APP_ID = 4;", f"public static int APP_ID = {int(api_id)};")
    edit(bv, 'public static String APP_HASH = "014b35b6184100b085b0d0572f9b5103";',
         f'public static String APP_HASH = "{api_hash}";')
else:
    print("[apply] TG_API_ID / TG_API_HASH not set, keeping upstream API credentials")

# 4. Mod features
mc = "TMessagesProj/src/main/java/org/telegram/messenger/MessagesController.java"
edit(mc,
     "    public boolean sendTyping(long dialogId, long threadMsgId, int action, String emojicon, int classGuid) {\n",
     "    public boolean sendTyping(long dialogId, long threadMsgId, int action, String emojicon, int classGuid) {\n"
     f"        if ({FQN}.hideTyping()) {{\n            return false;\n        }}\n")
edit(mc,
     "    public SponsoredMessagesInfo getSponsoredMessages(long dialogId) {\n",
     "    public SponsoredMessagesInfo getSponsoredMessages(long dialogId) {\n"
     f"        if ({FQN}.hideSponsored()) {{\n            return null;\n        }}\n")

# 5. Settings screen entry and hide-rows switches
sa = "TMessagesProj/src/main/java/org/telegram/ui/SettingsActivity.java"
edit(sa,
     "getString(R.string.SettingsLanguage), LocaleController.getCurrentLanguageName()));\n",
     "getString(R.string.SettingsLanguage), LocaleController.getCurrentLanguageName()));\n"
     "        items.add(SettingCell.Factory.of(40, IconBackgroundColors.GREEN.top, IconBackgroundColors.GREEN.bottom, "
     f"R.drawable.settings_features, \"Spoongram\", {FQN}.t(\"Mod settings\", \"Настройки мода\")));\n")
edit(sa,
     "            case 11:\n                presentSettingFragment(new PremiumPreviewFragment(\"settings\"));",
     "            case 40:\n                presentSettingFragment(new SpoonSettingsActivity());\n                break;\n"
     "            case 11:\n                presentSettingFragment(new PremiumPreviewFragment(\"settings\"));")
edit(sa,
     "        if (!getMessagesController().premiumFeaturesBlocked()) {\n"
     "            items.add(SettingCell.Factory.of(11,",
     f"        if (!{FQN}.hidePremiumRows() && !getMessagesController().premiumFeaturesBlocked()) {{\n"
     "            items.add(SettingCell.Factory.of(11,")
edit(sa,
     "        if (!getMessagesController().premiumFeaturesBlocked()) {\n"
     "            items.add(SettingCell.Factory.of(15,",
     f"        if (!{FQN}.hidePremiumRows() && !getMessagesController().premiumFeaturesBlocked()) {{\n"
     "            items.add(SettingCell.Factory.of(15,")
edit(sa,
     "        if (!getMessagesController().premiumPurchaseBlocked()) {\n"
     "            items.add(SettingCell.Factory.of(16,",
     f"        if (!{FQN}.hidePremiumRows() && !getMessagesController().premiumPurchaseBlocked()) {{\n"
     "            items.add(SettingCell.Factory.of(16,")
edit(sa,
     "        if (getMessagesController().starsPurchaseAvailable()) {\n",
     f"        if (!{FQN}.hideStarsRows() && getMessagesController().starsPurchaseAvailable()) {{\n")
gram_old_cond = ("ApplicationLoader.isBetaBuild() || ApplicationLoader.isStandaloneBuild() || ApplicationLoader.isHuaweiStoreBuild() || "
                 "(StarsController.getInstance(currentAccount, true).balanceAvailable() && "
                 "(StarsController.getInstance(currentAccount, true).hasTransactions() || "
                 "StarsController.getInstance(currentAccount, true).getBalance().positive()))")
edit(sa, f"        if ({gram_old_cond}) {{\n",
     f"        if (!{FQN}.hideStarsRows() && ({gram_old_cond})) {{\n")

print("[apply] done")
