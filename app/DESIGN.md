# Design System — Archival Folio (University Library System)

## Aesthetic Direction
**Oxford-Modern Archival Folio**: inspired by warm unbleached rag paper, fine letterpress rules, library card catalogues, and cloth-bound academic monographs. Zero generic purple/blue SaaS gradients, zero neon glows, zero drop-shadow soup.

## Color Tokens
- **Paper Canvas:** `#F7F4EE`
- **Archival Plate (Card Surface):** `#FFFFFF`
- **Desk Tray (Secondary Surface):** `#EFEAE0`
- **Deep Forest-Slate Ink (Header/Footer/Hero Staff Banner):** `#17221E`
- **Hairline Letterpress Rule:** `#DCD5C7`
- **Primary Ink:** `#1A1D1B` (14:1+ on paper)
- **Muted Ink:** `#525852` (6.2:1+ on paper)
- **Library Emerald-Pine Accent:** `#1E4D3B` (hover `#15382B`)
- **Warm Brass Folio Accent:** `#A67C37` (call numbers, queue badges, quote borders, active underlines)

## Semantic Status Tokens
- **Available / Active / Paid / On shelf:** `#E6F2EC` bg / `#165239` ink / `#B8DAC8` border
- **Requested / Waiting / Due today / Ready:** `#FBF2DF` bg / `#754E0B` ink / `#E8CFA0` border
- **Overdue / Unpaid / Suspended / Damaged:** `#FAE8E6` bg / `#8C2318` ink / `#E7BCB7` border
- **Returned / Neutral / Cancelled:** `#ECEAE4` bg / `#4A4D49` ink / `#D2CEC4` border

## Typography
- **Display & Editorial Serif:** `Newsreader` (fallback `Georgia, 'Times New Roman', serif`)
- **Body & UI Sans:** `Plus Jakarta Sans` (fallback `-apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif`)
- **Call Numbers / ISBNs / Barcodes / TLS Telemetry:** `JetBrains Mono` (fallback `ui-monospace, SFMono-Regular, monospace`)
- **Numerals:** `font-variant-numeric: tabular-nums` on balances, counts, due dates, and KPIs.

## Motion & Accessibility
- Subtle opacity/transform transitions (`160ms–240ms cubic-bezier(0.22, 1, 0.36, 1)`); disabled automatically under `prefers-reduced-motion: reduce`.
- Skip-to-content link, semantic landmarks (`header`, `nav`, `main`, `footer`), `scope="col"` tables, visible 2px focus rings, keyboard-accessible modal dialogs (`Escape` to close), `aria-live="polite"` toast region.
- Bespoke inline SVG cloth-bound monograph covers with blind-stamped frames, spine creases, and call-number labels — crisp at any resolution and 100% offline-ready.
