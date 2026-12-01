# نگاه مربی — Design System v1.40.0

Status: Approved design specification for implementation planning  
Branch: `design/system-v1.40.0`  
Baseline: `main` at `afcd45004ec53e66a8119effc8a67c55b54b9e9e`  
Product direction: Hybrid / Bold  
Reference: premium competitive-game interfaces (including the visual language of Smashing Four), adapted to a focused mentor tool.

## 1. Design intent

Build a distinctive, premium, game-informed interface without turning the product into a children's game or a generic admin dashboard. The interface must feel energetic, tactile and layered while keeping mentoring tasks, member data and navigation immediately understandable.

The game reference is a source of interaction and visual principles—not a template to copy. Do not reproduce its characters, artwork, icons, layouts or proprietary assets.

Priority order:
1. Information clarity and task completion.
2. Strong product identity and visual hierarchy.
3. Tactile surfaces, depth and restrained motion.
4. Decorative effects only when they reinforce meaning.

## 2. Product and navigation invariants

- Product name remains «نگاه مربی».
- The product is for the mentor managing one ring; ring-specific names and data must remain dynamic.
- Main destinations remain: Home, Members, Services/activities, Store, Settings (preserve the actual current navigation model when implementing; do not invent new destinations).
- Store is an independent menu destination, never a Home dashboard section disguised as a command center.
- The Home page remains a compact starting point, not a long operational report.
- Home shortcuts remain configurable from Settings.
- The weekly pulse is a compact entry point; its details open on a separate screen.
- Do not use the label «مرکز فرماندهی».
- Do not introduce a navigation item named “Work”.
- Use «دستیار مربی» for the assistant concept; do not revive the discarded “Signal” label.
- Existing domain workflows and data semantics must not be changed by a visual redesign.

## 3. Visual language

### 3.1 Overall composition

Use a hybrid of:
- 2D Compose layouts for precise information, text, lists and controls.
- Purpose-built illustrated/3D-feeling assets for selected high-value icons, badges, rewards and hero details.
- Layered surfaces with clear foreground/background separation.
- Small, deliberate highlights and edge lighting instead of continuous neon outlines.

The UI must not depend on a full-screen tinted overlay. Preserve the source artwork's natural color.

### 3.2 Background

- Shared background artwork: `docs/assets/forest-mountain-night.png` / current packaged `app_background` asset.
- Keep the same artwork across Forest, Frost, Mystic and Royal for this release, as previously requested.
- No global theme tint, color wash or translucent color layer over the artwork.
- Apply a neutral dark readability scrim only locally when text is placed directly over busy imagery; the scrim must not recolor the whole image.
- A user-selected custom background remains an explicit override and must not be silently replaced by theme switching or data-only restore.

### 3.3 Surface hierarchy

Use four clear elevation tiers:
1. Canvas: background artwork.
2. Base surface: opaque dark panels for primary content.
3. Raised surface: cards and grouped controls with a subtle border and restrained shadow.
4. Active/hero surface: selected feature panels with a theme-specific gradient or limited illustration.

Cards across all screens must use the same semantic surface tokens. The Settings screen is the reference for dark-card readability, not a one-off styling exception.

Avoid glassmorphism as the default card treatment. If blur/glass is used for a special hero, text must sit on a sufficiently opaque backing.

### 3.4 Shape system

- Compact controls: 12–16 dp corner radius.
- Standard cards: 18–22 dp.
- Hero panels: 24–28 dp.
- Circular geometry reserved for avatars, progress indicators and rank markers.
- Use consistent shape families; avoid mixing pill, sharp and oversized rounded shapes without semantic reason.

### 3.5 Depth and lighting

- Use one primary light direction per component.
- Depth comes from surface contrast, a short shadow, a thin edge and a restrained top highlight.
- Avoid multiple competing glow colors around every control.
- Reserve stronger glow for active, selected, reward and high-priority states.
- Press feedback: scale to approximately 0.98, with a short spring/ease and no layout shift.

## 4. Semantic color tokens

All screens must consume semantic tokens, never hard-coded theme colors. Existing `Neon.*` call sites may be kept temporarily behind a compatibility adapter, but new components must use semantic names. The current fixed purple card fill in `AK1Components.kt` must be replaced during implementation with theme-derived surface tokens.

| Semantic token | Purpose |
|---|---|
| `canvas` | fallback base behind the shared artwork |
| `surface` | standard opaque card |
| `surfaceRaised` | raised card / selected row |
| `surfaceInset` | inset field / secondary panel |
| `surfaceHero` | hero panel background |
| `textPrimary` | primary text |
| `textSecondary` | supporting text |
| `textMuted` | low-priority metadata |
| `accentPrimary` | primary action and focus |
| `accentSecondary` | secondary highlight |
| `accentReward` | points, achievements and rewards |
| `success` | completed/positive state |
| `warning` | attention required |
| `danger` | destructive/error state |
| `outline` | card/control boundary |
| `outlineFocus` | keyboard/accessibility focus |

### 4.1 Theme identities

The four theme identities are preserved. Themes change semantic colors and selected decorative accents—not layout, data, contrast rules or component geometry.

| Theme | Primary identity | Secondary identity | Reward accent | Surface direction |
|---|---|---|---|---|
| Forest / جنگلی | forest green | mint | warm gold | deep green-black |
| Frost / یخی | ice blue | cool cyan | pale gold | deep blue-black |
| Mystic / جادویی | violet | soft lavender | warm gold | deep aubergine |
| Royal / سلطنتی | antique gold | muted jade | bright gold | deep charcoal-brown |

Rules:
- Theme palettes must define every semantic token.
- Text contrast must be checked independently for each theme.
- Never use accent color alone to communicate status; pair it with an icon/label.
- Do not apply a theme-colored overlay to the shared background.
- Avoid using all accent colors simultaneously in one component.

## 5. Typography and information density

- Persian-first typeface remains Vazirmatn.
- Preserve correct Arabic/Persian shaping; letter spacing remains zero for joined script.
- Use the existing typography scale as the baseline, with the following minimums for essential UI:
  - Primary body: 14 sp.
  - Dense metadata: 12 sp only when non-essential.
  - Button labels: 14 sp or larger.
  - Critical values and section headings: 16–24 sp according to hierarchy.
- Body text line-height should remain generous enough for Persian diacritics and multi-line labels.
- Avoid long all-caps/Latin-style labels and avoid overusing bold.
- Each screen should have one clear primary heading and no more than two competing emphasis levels.

## 6. Spacing and layout grid

Use a 4 dp base grid. Recommended spacing tokens:
- `space1 = 4dp`
- `space2 = 8dp`
- `space3 = 12dp`
- `space4 = 16dp`
- `space5 = 20dp`
- `space6 = 24dp`
- `space8 = 32dp`

Screen gutters: 16 dp on compact phones, 20 dp on wider phones.  
Card internal padding: 14–18 dp.  
Between independent sections: 16–20 dp.  
Between related controls: 8–12 dp.

Do not reduce text size to solve density. Reduce redundant labels, group related actions and move secondary detail to a dedicated screen.

## 7. Component specifications

### 7.1 Primary action

- Filled, high-contrast surface using `accentPrimary`.
- One dominant primary action per screen region.
- Minimum touch target: 48 × 48 dp.
- Disabled state must be visibly disabled without relying on opacity alone.

### 7.2 Secondary action

- Tonal or outlined surface; visually subordinate to primary.
- Do not wrap every secondary action in a large glowing card.

### 7.3 Standard card

- Opaque theme-derived surface.
- Consistent radius, border and internal padding.
- Optional single accent rail/icon; no mandatory gradient.
- Clickable cards have clear pressed and focus states.

### 7.4 Hero card

- Reserved for ring identity or a single high-priority feature.
- May use layered illustration, subtle gradient and one controlled glow.
- Text must remain legible on a stable dark backing.
- Never stack multiple hero cards before the first useful action.

### 7.5 Quick shortcut

- Configurable through Settings.
- Use a consistent icon tile, short label and clear pressed state.
- Home shows only enabled shortcuts.
- Group shortcuts by task family when the number grows; avoid a dense wall of equally weighted tiles.
- Store remains accessible from main navigation even if its Home shortcut is disabled.

### 7.6 Status and badges

- Success, warning, danger and neutral states have fixed semantic meanings.
- Badge text must be short and readable.
- Avoid decorative badges on ordinary metadata.
- A warning badge must lead to the relevant action/detail.

### 7.7 Progress, rank and reward

- Progress visuals must have a textual value or label.
- Rank and reward illustrations may use custom 3D-style artwork, but must not replace the real rank/level value.
- Use motion only on meaningful transitions (level-up, reward received, task completion), never as a constant loop.

### 7.8 Lists and member rows

- Name and primary status are visually dominant.
- Secondary details are grouped and truncated gracefully.
- Rows must support large text, long Persian names and narrow screens.
- Selection and warning states must not rely on color alone.

## 8. Home screen composition

The Home screen is the first implementation target and follows this order:

1. Ring identity hero: ring name, profile image/avatar and compact date context.
2. Weekly pulse card: one compact summary and clear route to the full weekly pulse.
3. Configurable quick shortcuts: only the mentor-selected shortcuts.
4. Optional concise contextual message when it changes the next useful action.

Do not place long activity histories, full attendance operations, session management or large analytics charts on Home. Those belong in their own destinations.

Home must not become a dashboard with many equally weighted cards. It should answer:
- Which ring am I managing?
- What is the most relevant current pulse?
- Where can I go next?

## 9. Motion and interaction

- Use motion to confirm an action, reveal hierarchy or communicate state.
- Press feedback: 100–180 ms.
- Small state transition: 160–240 ms.
- Larger navigation/hero transition: 220–320 ms.
- Respect system animation scale and reduced-motion expectations.
- Avoid parallax or continuous animated background effects.
- Loading, empty, error and success states must be designed explicitly.
- Back navigation and system bars must remain predictable.

## 10. Accessibility and quality gates

- Touch targets at least 48 dp.
- Text contrast target: WCAG AA (4.5:1 for normal text; 3:1 for large text and meaningful UI boundaries).
- Support Android font scaling without clipping or overlapping.
- Provide content descriptions for meaningful icons; decorative artwork is excluded from accessibility traversal.
- Maintain RTL layout and correct ordering of mixed Persian/Latin values.
- Test on narrow and large phones, with font scale 1.0 and 1.3.
- Do not encode meaning only with color, glow, animation or icon shape.

## 11. Design-system architecture for implementation

Create a single source of truth in the Compose theme layer:
- `AK1ColorTokens`: semantic tokens resolved from the active ThemeMode.
- `AK1Spacing`: spacing scale.
- `AK1Shapes`: component shape scale.
- `AK1Typography`: Persian-first text styles.
- `AK1Motion`: shared interaction specs.
- Reusable components: `AK1Card`, `AK1PrimaryButton`, `AK1SecondaryButton`, `AK1ShortcutTile`, `AK1StatusBadge`, `AK1Progress`.

Implementation constraints:
- Do not rewrite business logic as part of the design-token migration.
- Keep existing public composable signatures or provide adapters while screens migrate incrementally.
- Replace fixed card colors with theme tokens.
- Remove hard-coded screen-level colors progressively; token migration must be auditable.
- Theme selection must never modify member data, backup payloads or restore behavior.
- Backup restore must be data-only by default; theme, background, shortcuts and visual preferences remain local to the destination install unless the user explicitly chooses a separate settings restore.

## 12. Rollout and acceptance criteria

This specification completes Stage 2 (Design System definition). It does not claim that the UI has already been implemented.

Implementation sequence:
1. Build token layer and compatibility adapter.
2. Migrate shared cards/buttons/badges.
3. Implement the Home screen against this system.
4. Validate all four themes on Home.
5. Extend components and patterns to Members, Assistant, Sessions, Missions, Store and Settings.
6. Run UI, accessibility, backup-isolation and regression tests before release.

Stage 2 acceptance:
- [x] Four theme identities and shared untinted background rule documented.
- [x] Semantic color, typography, spacing, shape and motion tokens specified.
- [x] Reusable component behavior and accessibility requirements specified.
- [x] Home information hierarchy and content exclusions specified.
- [x] Existing product/navigation decisions carried forward.
- [x] Data-only restore and local visual preference isolation documented.
- [ ] Compose tokens/components implemented — Stage 3 implementation.
- [ ] Home screen rendered and validated on device — Stage 3/4 verification.

## 13. Baseline audit notes

The current `main` branch already contains:
- Four theme modes in `ThemeState.kt` and theme palettes in `AK1Theme.kt`.
- Shared background resolution in `AppBackground.kt`, with comments explicitly prohibiting tinting the shared artwork.
- Persian-first Vazirmatn typography in `Typography.kt`.
- Reusable card/button primitives in `AK1Components.kt`.
- A compact Home composition in `HomeDashboardScreen.kt` with ring hero, weekly pulse and configurable shortcuts.

Gaps to address during implementation:
- `CardSurfaceFill` and `CardSurfaceBorder` are fixed colors rather than theme-resolved semantic tokens.
- The shared button treatment still applies strong multi-color gradient/glow by default.
- Home hero fallback colors are hard-coded instead of theme-derived.
- The existing UI has both legacy and newer Home screen implementations; Stage 3 must verify the actual navigation entry point before editing either.
- The current app id remains `com.kichikan.ak1`; the side-by-side installation requirement is a separate build-configuration task, not a visual token change.

## References

- Product repository: https://github.com/KICHIKAN1379/AK1
- Current baseline commit: https://github.com/KICHIKAN1379/AK1/commit/afcd45004ec53e66a8119effc8a67c55b54b9e9e
- Existing UI theme package: `app/src/main/java/com/kichikan/ak1/ui/theme/`
- Existing Home implementation: `app/src/main/java/com/kichikan/ak1/ui/screens/HomeDashboardScreen.kt`
