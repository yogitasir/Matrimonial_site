"""Generate PDF from KT markdown documentation."""
from pathlib import Path
import re
from fpdf import FPDF


DOCS_DIR = Path(__file__).parent
MD_FILE = DOCS_DIR / "Eternal-Ties-Project-KT-Documentation.md"
PDF_FILE = DOCS_DIR / "Eternal-Ties-Project-KT-Documentation.pdf"


class KTPdf(FPDF):
    def header(self):
        if self.page_no() > 1:
            self.set_font("Helvetica", "I", 8)
            self.set_text_color(100, 100, 100)
            self.cell(0, 6, "Eternal Ties - Matrimony Site | KT Documentation", align="C")
            self.ln(2)

    def footer(self):
        self.set_y(-12)
        self.set_font("Helvetica", "I", 8)
        self.set_text_color(100, 100, 100)
        self.cell(0, 8, f"Page {self.page_no()}", align="C")


def sanitize(text: str) -> str:
    text = text.replace("\u2014", "-").replace("\u2013", "-")
    text = text.replace("\u2192", "->").replace("\u2022", "*")
    text = text.replace("\u2018", "'").replace("\u2019", "'")
    text = text.replace("\u201c", '"').replace("\u201d", '"')
    return text.encode("latin-1", errors="replace").decode("latin-1")


def strip_md_inline(text: str) -> str:
    text = re.sub(r"\*\*(.+?)\*\*", r"\1", text)
    text = re.sub(r"`(.+?)`", r"\1", text)
    text = re.sub(r"\[(.+?)\]\(.+?\)", r"\1", text)
    return text.strip()


def is_table_row(line: str) -> bool:
    return line.strip().startswith("|") and line.strip().endswith("|")


def is_table_sep(line: str) -> bool:
    return bool(re.match(r"^\|\s*[-:| ]+\|\s*$", line.strip()))


def parse_table_rows(lines: list[str]) -> list[list[str]]:
    rows = []
    for line in lines:
        if is_table_sep(line):
            continue
        cells = [strip_md_inline(c.strip()) for c in line.strip().strip("|").split("|")]
        rows.append(cells)
    return rows


def safe_multi_cell(pdf: KTPdf, h: float, text: str):
    pdf.set_x(pdf.l_margin)
    pdf.multi_cell(0, h, text)


def render_table(pdf: KTPdf, rows: list[list[str]]):
    if not rows:
        return
    col_count = max(len(r) for r in rows)
    usable_width = pdf.w - pdf.l_margin - pdf.r_margin
    col_width = usable_width / col_count

    for idx, row in enumerate(rows):
        while len(row) < col_count:
            row.append("")
        pdf.set_font("Helvetica", "B" if idx == 0 else "", 8)
        if idx == 0:
            pdf.set_fill_color(72, 0, 11)
            pdf.set_text_color(255, 255, 255)
        else:
            pdf.set_fill_color(245, 245, 245)
            pdf.set_text_color(0, 0, 0)
        pdf.set_x(pdf.l_margin)
        for cell in row:
            pdf.cell(col_width, 6, sanitize(cell)[:80], border=1, fill=True)
        pdf.ln(6)
    pdf.set_x(pdf.l_margin)
    pdf.ln(2)


def render_code_block(pdf: KTPdf, lines: list[str]):
    pdf.set_font("Courier", "", 7)
    pdf.set_fill_color(245, 245, 245)
    pdf.set_text_color(40, 40, 40)
    block = "\n".join(lines)
    pdf.set_x(pdf.l_margin)
    pdf.multi_cell(0, 3.5, sanitize(block), fill=True)
    pdf.ln(2)


def main():
    lines = sanitize(MD_FILE.read_text(encoding="utf-8")).splitlines()
    pdf = KTPdf()
    pdf.set_auto_page_break(auto=True, margin=15)
    pdf.add_page()

    i = 0
    in_code = False
    code_lines: list[str] = []
    table_lines: list[str] = []

    while i < len(lines):
        line = lines[i].rstrip()

        if line.strip().startswith("```"):
            if in_code:
                render_code_block(pdf, code_lines)
                code_lines = []
                in_code = False
            else:
                in_code = True
            i += 1
            continue

        if in_code:
            code_lines.append(line)
            i += 1
            continue

        if is_table_row(line):
            table_lines.append(line)
            i += 1
            if i >= len(lines) or not is_table_row(lines[i]):
                render_table(pdf, parse_table_rows(table_lines))
                table_lines = []
            continue

        if not line.strip():
            pdf.ln(2)
            i += 1
            continue

        if line.startswith("# "):
            pdf.ln(4)
            pdf.set_font("Helvetica", "B", 18)
            pdf.set_text_color(72, 0, 11)
            safe_multi_cell(pdf, 8, strip_md_inline(line[2:]))
            pdf.ln(2)
        elif line.startswith("## "):
            pdf.ln(3)
            pdf.set_font("Helvetica", "B", 13)
            pdf.set_text_color(107, 13, 26)
            safe_multi_cell(pdf, 6, strip_md_inline(line[3:]))
            pdf.ln(1)
        elif line.startswith("### "):
            pdf.ln(2)
            pdf.set_font("Helvetica", "B", 11)
            pdf.set_text_color(50, 50, 50)
            safe_multi_cell(pdf, 5, strip_md_inline(line[4:]))
        elif line.startswith("---"):
            pdf.ln(2)
            pdf.set_draw_color(200, 200, 200)
            y = pdf.get_y()
            pdf.line(pdf.l_margin, y, pdf.w - pdf.r_margin, y)
            pdf.ln(3)
        elif line.startswith("- ") or line.startswith("* "):
            pdf.set_font("Helvetica", "", 9)
            pdf.set_text_color(0, 0, 0)
            safe_multi_cell(pdf, 4, "  * " + strip_md_inline(line[2:]))
        elif re.match(r"^\d+\.\s", line):
            pdf.set_font("Helvetica", "", 9)
            pdf.set_text_color(0, 0, 0)
            safe_multi_cell(pdf, 4, "  " + strip_md_inline(line))
        else:
            safe_multi_cell(pdf, 4, strip_md_inline(line))

        i += 1

    pdf.output(str(PDF_FILE))
    print(f"PDF created successfully: {PDF_FILE}")


if __name__ == "__main__":
    main()
