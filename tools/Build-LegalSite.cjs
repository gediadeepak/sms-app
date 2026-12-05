// Build the controlled policy documents without dependencies or remote assets.
const fs = require('node:fs');
const path = require('node:path');
const root = path.resolve(__dirname, '..');
const out = path.join(root, 'docs/site');
fs.mkdirSync(out, {recursive:true});
const escape = text => text.replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;').replaceAll('"','&quot;');
const inline = text => escape(text).replace(/\[([^\]]+)\]\(([^)]+)\)/g, (_, label, href) => {
  if (!/^(https:\/\/|mailto:|[a-z-]+\.html$)/.test(href)) throw Error('Unsupported policy link');
  return `<a href="${href}">${label}</a>`;
});
const css = `:root{color-scheme:light dark;--bg:#f4f7ff;--paper:#fff;--ink:#17243d;--muted:#4a5973;--line:#d7dfef;--link:#244ecb}@media(prefers-color-scheme:dark){:root{--bg:#11151e;--paper:#1a202c;--ink:#f1f4fc;--muted:#c0c9dd;--line:#3c475f;--link:#a9c3ff}}*{box-sizing:border-box}body{margin:0;background:var(--bg);color:var(--ink);font:1rem/1.75 system-ui,sans-serif}header,main,footer{max-width:56rem;margin:auto;padding:1.5rem}header{display:flex;flex-wrap:wrap;gap:1rem;align-items:center;justify-content:space-between}header>a{font-size:1.3rem;font-weight:750;text-decoration:none}nav{display:flex;flex-wrap:wrap;gap:1rem}a{color:var(--link);overflow-wrap:anywhere;text-underline-offset:.2em}a:focus-visible{outline:3px solid var(--link);outline-offset:4px}main{background:var(--paper);border:1px solid var(--line);border-radius:1rem;padding:clamp(1.25rem,5vw,3rem)}h1{font-size:clamp(1.8rem,5vw,2.6rem);line-height:1.2;margin-top:0}h2{font-size:1.35rem;line-height:1.4;margin-top:2.2rem}p{margin:1rem 0}footer{color:var(--muted)}.skip{position:absolute;left:-9999px}.skip:focus{left:1rem;top:1rem;background:var(--paper);padding:1rem}`;
const documents = {'privacy.html':'docs/PRIVACY.md', 'support.html':'docs/legal/support.md', 'delete-account.html':'docs/legal/delete-account.md'};
for (const [name, source] of Object.entries(documents)) {
  const md=fs.readFileSync(path.join(root,source),'utf8').replaceAll('\r\n','\n').trim();
  if (/sandesh|TODO|TBD|:8880/i.test(md)) throw Error(`Unfinished branding/content: ${source}`);
  const title=md.split('\n')[0].slice(2);
  const body=md.split(/\n\s*\n/).map(block => {
    if(block.startsWith('# ')) return `<h1>${inline(block.slice(2))}</h1>`;
    if(block.startsWith('## ')) return `<h2>${inline(block.slice(3))}</h2>`;
    return `<p>${inline(block.replaceAll('\n',' '))}</p>`;
  }).join('\n');
  fs.writeFileSync(path.join(out,name), `<!doctype html>\n<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><meta name="description" content="${escape(title)} — ShrijiItServices Software developer"><title>${escape(title)}</title><style>${css}</style></head><body><a class="skip" href="#content">Skip to content</a><header><a href="privacy.html">DirectMessage</a><nav aria-label="Information"><a href="privacy.html">Privacy</a><a href="support.html">Support</a><a href="delete-account.html">Delete account</a></nav></header><main id="content">${body}</main><footer>ShrijiItServices Software developer · <a href="mailto:support@shrijiitservices.com">support@shrijiitservices.com</a></footer></body></html>\n`);
}
fs.writeFileSync(path.join(root,'docs/.nojekyll'),'');
console.log('Built DirectMessage privacy, support and account-deletion pages.');
