class CodeBlock {
  static TOKENS = /(?<comment>\/\/.*)|(?<key>"(?:\\.|[^"\\])*"(?=\s*:))|(?<string>"(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*')|(?<keyword>\b(?:boolean|class|else|extends|false|final|for|if|implements|int|new|null|public|return|static|true|void)\b)|(?<function>\b[a-z]\w*(?=\())|(?<type>\b[A-Z]\w*)/g;

  constructor(text) {
    this.text = text;
    this.pre = document.createElement('pre');
    this.pre.append(...this.highlight());
    this.button = document.createElement('button');
    this.button.type = 'button';
    this.button.textContent = 'Copy';
    this.button.addEventListener('click', () => this.copy());
    this.element = document.createElement('div');
    this.element.className = 'code';
    this.element.append(this.button, this.pre);
  }

  highlight() {
    const parts = [];
    let end = 0;
    for (const match of this.text.matchAll(CodeBlock.TOKENS)) {
      const token = document.createElement('span');
      token.className = Object.keys(match.groups).find(name => match.groups[name] !== undefined);
      token.textContent = match[0];
      parts.push(this.text.slice(end, match.index), token);
      end = match.index + match[0].length;
    }
    return [...parts, this.text.slice(end)];
  }

  async copy() {
    try {
      await navigator.clipboard.writeText(this.text);
      this.button.textContent = 'Copied';
    } catch {
      getSelection().selectAllChildren(this.pre);
      this.button.textContent = 'Press Ctrl+C';
    }
    setTimeout(() => {
      this.button.textContent = 'Copy';
    }, 1500);
  }
}

class Steps {
  constructor(mermaid) {
    this.element = document.createElement('ol');
    for (const [, step] of mermaid.matchAll(/\["(.*?)"\]/g)) {
      const item = document.createElement('li');
      item.textContent = step;
      this.element.append(item);
    }
  }
}

class Alert {
  static MARKER = /^\[!(\w+)\]\s*/;

  constructor(kind, content) {
    const label = document.createElement('p');
    label.className = 'label';
    label.textContent = kind[0].toUpperCase() + kind.slice(1);
    this.element = document.createElement('div');
    this.element.className = `alert ${kind}`;
    this.element.append(label, ...content);
  }

  static fromQuote(quote) {
    const first = quote.querySelector('p');
    const match = first?.textContent.match(Alert.MARKER);
    if (!match) return null;
    first.firstChild.data = first.firstChild.data.slice(match[0].length);
    if (!first.textContent) first.remove();
    return new Alert(match[1].toLowerCase(), quote.childNodes);
  }
}

class Docs {
  constructor(markdown, pageUrl) {
    const template = document.createElement('template');
    template.innerHTML = marked.parse(markdown);
    this.content = template.content;
    this.addAnchors();
    this.convertAlerts();
    this.convertCode();
    this.wrapTables();
    this.resolveLinks(pageUrl);
    this.contents = this.content.querySelector('h1 ~ ul');
    this.contents?.remove();
  }

  addAnchors() {
    for (const heading of this.content.querySelectorAll('h1, h2, h3')) {
      heading.id = heading.textContent.toLowerCase().replace(/[^\w\s-]/g, '').trim().replace(/\s/g, '-');
      if (heading.tagName === 'H1') continue;
      const link = document.createElement('a');
      link.href = `#${heading.id}`;
      link.append(...heading.childNodes);
      heading.append(link);
    }
  }

  convertAlerts() {
    for (const quote of this.content.querySelectorAll('blockquote')) {
      const alert = Alert.fromQuote(quote);
      if (alert) quote.replaceWith(alert.element);
    }
  }

  convertCode() {
    for (const code of this.content.querySelectorAll('pre code')) {
      const text = code.textContent.trimEnd();
      const block = code.className === 'language-mermaid' ? new Steps(text) : new CodeBlock(text);
      code.parentElement.replaceWith(block.element);
    }
  }

  wrapTables() {
    for (const table of this.content.querySelectorAll('table')) {
      const wrapper = document.createElement('div');
      wrapper.className = 'scroll';
      table.replaceWith(wrapper);
      wrapper.append(table);
    }
  }

  resolveLinks(pageUrl) {
    for (const link of this.content.querySelectorAll('a')) {
      const href = link.getAttribute('href');
      if (!href.startsWith('#')) link.href = new URL(href, pageUrl);
    }
  }
}

class DocsPage {
  constructor(file) {
    this.fileUrl = `https://raw.githubusercontent.com/gradleuu/Monumentum/master/${file}`;
    this.pageUrl = `https://github.com/gradleuu/Monumentum/blob/master/${file}`;
    this.nav = document.querySelector('nav');
    this.main = document.querySelector('main');
  }

  async load() {
    try {
      const response = await fetch(this.fileUrl);
      if (!response.ok) throw new Error(`HTTP ${response.status}`);
      this.show(new Docs(await response.text(), this.pageUrl));
    } catch (error) {
      this.showError(error);
    }
  }

  show(docs) {
    if (docs.contents) this.nav.replaceChildren(docs.contents);
    this.main.replaceChildren(docs.content);
    if (location.hash) document.getElementById(location.hash.slice(1))?.scrollIntoView();
  }

  showError(error) {
    const link = document.createElement('a');
    link.href = this.pageUrl;
    link.textContent = 'Read them on GitHub';
    const message = document.createElement('p');
    message.append(`Couldn't load the docs (${error.message}). `, link, '.');
    this.main.replaceChildren(message);
  }
}

new DocsPage('MonumentumApi/README.md').load();
