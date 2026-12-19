"""Build the static preview using only the browser assets from the Java app."""
from pathlib import Path
from shutil import copyfile

source = Path("src/main/resources/static")
output = Path("target/site")
output.mkdir(parents=True, exist_ok=True)
for name in ("store.js", "style.css"):
    copyfile(source / name, output / name)
copyfile("demo/demo.js", output / "demo.js")
html = (source / "index.html").read_text(encoding="utf-8")
html = html.replace('<script src="store.js"', '<script src="demo.js" defer></script>\n  <script src="store.js"')
html = html.replace("<body>", """<body data-demo>
  <div class="demo-note">Browser demo · Sample data resets on reload ·
    <a href="https://github.com/Naveenmengani/shopping-cart-project">View Java source</a>
  </div>""")
(output / "index.html").write_text(html, encoding="utf-8")
