# AIChat

Reusable AI chat panel for the Glowing Cat Java/JavaFX apps. It provides LLM
vendor clients (OpenAI-compatible, Anthropic, and others), a WebView-based chat
view with Markdown, syntax highlighting (highlight.js) and MathJax, document
editing tools, and a local embedding index.

Maven coordinates: `com.glowingcat:aichat`. Requires Java 21 and JavaFX 21.

## Using it in an app

Add it as a git submodule at `aichat/` and list it as a module of the app's
parent POM:

```
git submodule add https://github.com/richlesh/AIChat.git aichat
git -C aichat checkout v<version>
```

```xml
<module>aichat</module>
```

Clone an app with `git clone --recurse-submodules <url>`, or run
`git submodule update --init` in an existing clone. CI checkouts need
`submodules: recursive`.

The POM has no `<parent>`. It defines its own `commonmark.version`,
`javafx.version`, `javafx.scope`, and OS-activated `javafx.platform` profiles.
Use `-P release` to make the JavaFX dependencies `provided`.

## Building

```
mvn package
```

## License

GNU General Public License v3.0 or later. See [LICENSE](LICENSE).
