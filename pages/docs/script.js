const TOKENS = /(?<comment>\/\/.*)|(?<key>"(?:\\.|[^"\\])*"(?=\s*:))|(?<string>"(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*')|(?<keyword>\b(?:boolean|class|else|extends|false|final|for|if|implements|int|new|null|public|return|static|true|void)\b)|(?<function>\b[a-z]\w*(?=\())|(?<type>\b[A-Z]\w*)/g;

function create(tag, properties, ...children) {
  const element = Object.assign(document.createElement(tag), properties);
  element.append(...children);
  return element;
}

class CodeBlock {
  constructor(text) {
    this.pre = create('pre', {}, ...this.highlight(text));
    this.button = create('button', {type: 'button', onclick: () => this.copy()}, 'Copy');
    this.element = create('div', {className: 'code'}, this.button, this.pre);
  }

  * highlight(text) {
    let end = 0;
    for (const {0: token, index, groups} of text.matchAll(TOKENS)) {
      yield text.slice(end, index);
      yield create('span', {className: Object.keys(groups).find(name => groups[name])}, token);
      end = index + token.length;
    }
    yield text.slice(end);
  }

  async copy() {
    try {
      await navigator.clipboard.writeText(this.pre.textContent);
      this.button.textContent = 'Copied';
    } catch {
      getSelection().selectAllChildren(this.pre);
      this.button.textContent = 'Press Ctrl+C';
    }
    setTimeout(() => this.button.textContent = 'Copy', 1500);
  }
}

class DocsPage {
  constructor(file) {
    this.file = `https://raw.githubusercontent.com/gradleuu/Monumentum/master/${file}`;
    this.source = `https://github.com/gradleuu/Monumentum/blob/master/${file}`;
    this.main = document.querySelector('main');
  }

  async load() {
    try {
      const response = await fetch(this.file);
      if (!response.ok) throw new Error(`HTTP ${response.status}`);
      this.show(await response.text());
    } catch (error) {
      const link = create('a', {href: this.source}, 'Read them on GitHub');
      this.main.replaceChildren(create('p', {}, `Couldn't load the docs (${error.message}). `, link, '.'));
    }
  }

  show(markdown) {
    const {content} = create('template', {innerHTML: marked.parse(markdown)});
    const each = (selector, convert) => content.querySelectorAll(selector).forEach(convert);
    each('h1, h2, h3', this.addAnchor);
    each('blockquote', this.convertAlert);
    each('pre', this.convertCode);
    each('table', table => table.replaceWith(create('div', {className: 'scroll'}, table.cloneNode(true))));
    each('a:not([href^="#"])', link => link.href = new URL(link.getAttribute('href'), this.source));

    document.querySelector('nav').replaceChildren(content.querySelector('h1 ~ ul') ?? '');
    this.main.replaceChildren(content);
    if (location.hash) document.getElementById(location.hash.slice(1))?.scrollIntoView();
  }

  addAnchor(heading) {
    heading.id = heading.textContent.toLowerCase().replace(/[^\w\s-]/g, '').trim().replace(/\s/g, '-');
    if (heading.tagName !== 'H1') heading.append(create('a', {href: `#${heading.id}`}, ...heading.childNodes));
  }

  convertAlert(quote) {
    const first = quote.querySelector('p');
    const [marker, kind] = first?.textContent.match(/^\[!(\w+)\]\s*/) ?? [];
    if (!kind) return;
    first.firstChild.data = first.firstChild.data.slice(marker.length);
    const label = create('p', {className: 'label'}, kind[0] + kind.slice(1).toLowerCase());
    quote.replaceWith(create('div', {className: `alert ${kind.toLowerCase()}`}, label, ...quote.childNodes));
  }

  convertCode(pre) {
    const text = pre.textContent.trimEnd();
    const steps = [...text.matchAll(/\["(.*?)"\]/g)].map(([, step]) => create('li', {}, step));
    const isDiagram = pre.querySelector('.language-mermaid');
    pre.replaceWith(isDiagram ? create('ol', {}, ...steps) : new CodeBlock(text).element);
  }
}

new DocsPage('MonumentumApi/README.md').load();
