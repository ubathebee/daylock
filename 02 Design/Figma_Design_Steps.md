# Daylock in Figma: steps

Goal: one Figma file called "Daylock" in the Neunorth team, holding the six screens, the colour and text styles, the shared components and a clickable prototype.

The design source to copy from is in this folder, under "Mockup source". The full rules are in 01 Brief, Daylock_Brief.md.

## Route A: Claude builds it (recommended)

1. In Claude Code, type /mcp, find plugin:marketing:figma and sign in with the Figma account that belongs to the Neunorth team. Press Reconnect if it shows.
2. If the tools still do not appear, start a new Claude Code session.
3. Ask Claude: "Build the Daylock Figma file in the Neunorth team from 02 Design."
4. Claude creates the file and does steps 3 to 10 of Route B.
5. Check the file, then save its link in this folder as Figma_Link.md.

## Route B: build it by hand

1. In Figma, open the Neunorth team. Create a project called "Personal Projects", then a new design file inside it called "Daylock".
2. Add four pages: Cover, Foundations, Components, Screens.
3. Fonts: make sure IBM Plex Sans and Roboto are available (both are Google Fonts, built into Figma).
4. Colour styles, on the Foundations page:
   - bg/base #1E1F22
   - bg/lock #121315
   - surface/card #2A2B2F
   - surface/raised #34353A
   - line/divider #2E2F34
   - line/border #3A3B40
   - text/primary #F8F8F8
   - text/secondary #A3A6B4
   - text/disabled #8F92A1
   - accent/cream #F9EFE5
   - accent/on-cream #000000
5. Text styles:
   - Display: IBM Plex Sans SemiBold 64
   - Number large: IBM Plex Sans SemiBold 44
   - Title: IBM Plex Sans SemiBold 26 to 28
   - Section: IBM Plex Sans SemiBold 17
   - Body: Roboto Regular 16
   - Body small: Roboto Regular 14 to 15
   - Caption: Roboto Regular 12 to 13
6. Components, on the Components page, each with auto layout:
   - Button primary (cream fill, black text, 14 radius, 52 high) and Button disabled
   - Chip (44 high, 12 radius) with a selected variant in cream
   - App row (40 round initial tile, name, minutes or checkbox, 56 high)
   - Card (surface/card, 18 to 24 radius)
   - Setup step (number or tick circle, title, description)
   - Bottom bar (pill, 32 radius, Apps and Limit tabs, round 56 cream Today button in the middle)
   - Progress ring (track #3A3B40, cream arc)
7. Screens, on the Screens page: six frames at 390 x 844, 80 apart in a row:
   1. Setup
   2. Today
   3. Watched apps
   4. Daily allowance
   5. Lock screen
   6. Emergency unlock
   Rebuild each one from the matching file in Mockup source, using the styles and components above.
8. Prototype links:
   - Bottom bar tabs link Today, Watched apps and Daily allowance.
   - Lock screen "Emergency unlock" links to Emergency unlock.
   - Emergency unlock back arrow links to Lock screen.
9. Cover page: name, one line on what the app does, and a credit line: "Visual direction from the EasyPay E-Wallet Digital Payment App community file by Nickelfox."
10. Share the file with view access for the team and save its link here as Figma_Link.md.

## Done when

1. All six screens use only the colour and text styles, with no loose hex values.
2. The prototype plays from Today through every screen.
3. The Figma link is saved in this folder.
