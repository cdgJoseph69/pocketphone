# Publishing Pocket Phone on Modrinth (Minecraft 26.3)

Modrinth is a website upload, so nothing here runs automatically. Work through this list.

## 1. Before you build

- [ ] `gradle.properties`: set `mod_author` to your name.
- [ ] `LICENSE`: replace `YOUR_NAME`. It is MIT; if you prefer another license, change `LICENSE`, `"license"` in `fabric.mod.json`, and the license on the Modrinth page so all three agree (Modrinth asks that metadata is consistent).
- [ ] Replace `src/main/resources/assets/pocketphone/textures/item/phone.png` with your own 16x16 art. The one in the project is a placeholder so the item is visible while testing.
- [ ] Test in `./gradlew runClient`: craft it, open every app, and try Messages with a second player (a LAN world works).

## 2. Build

`./gradlew build` makes `build/libs/pocketphone-1.0.0+mc26.3.jar`. Upload that one, not the `-sources` jar.

## 3. Create the Modrinth project

| Field | Value |
| --- | --- |
| Type | Mod |
| Name | Pocket Phone (just the name, no extra words) |
| URL slug | `pocketphone`, if free. Check first, and pick another if it is taken. |
| Summary | `modrinth/summary.txt` (plain text, does not repeat the name) |
| Description | `modrinth/description.md` |
| Categories | Utility, Social |
| Client side | Required |
| Server side | Required (the phone is an item, so the server needs it too) |
| License | MIT (or whatever you chose above) |
| Icon | Your own art |
| Links | Add source and issues links only once they are public |

## 4. Upload the first version

| Field | Value |
| --- | --- |
| File | `pocketphone-1.0.0+mc26.3.jar` |
| Version number | `1.0.0+mc26.3` |
| Version title | Pocket Phone 1.0.0 for 26.3 |
| Changelog | `modrinth/changelog-1.0.0.md` |
| Release channel | **Beta** until you have played it, then switch to Release |
| Loader | Fabric |
| Game version | 26.3 |
| Dependencies | Fabric API, required |

## 5. Rules worth reading first

Modrinth's Content Rules were updated in August 2026 with a section on generative AI. As far as I saw, it requires honest disclosure of AI use in making and publishing a project, forbids AI-generated images on the project page (icon, gallery, description art), and says a project cannot be entirely or primarily AI-generated content. This project's code and the text drafts in `modrinth/` were written by an AI assistant. Read the current rules (modrinth.com/legal/rules) and decide what that means for your release: for example, make your own changes, write the page text in your own words, draw your own icon and texture, and use Modrinth's disclosure option where it applies.

Also keep the page free of other games' names and logos.
