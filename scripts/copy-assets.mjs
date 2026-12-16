// Copies the CSS and fonts that come with npm packages into public/vendor,
// so the static site can serve them. Run by `npm run dev` and `npm run release`.
import { cpSync, mkdirSync, rmSync } from "node:fs";

const vendor = "public/vendor";
rmSync(vendor, { recursive: true, force: true });
mkdirSync(vendor, { recursive: true });

const copies = [
  ["node_modules/tufte-css/tufte.css", `${vendor}/tufte/tufte.css`],
  ["node_modules/tufte-css/et-book", `${vendor}/tufte/et-book`],
  ["node_modules/katex/dist/katex.min.css", `${vendor}/katex/katex.min.css`],
  ["node_modules/katex/dist/fonts", `${vendor}/katex/fonts`],
];

for (const [from, to] of copies) {
  cpSync(from, to, { recursive: true });
  console.log(`copied ${from} -> ${to}`);
}
