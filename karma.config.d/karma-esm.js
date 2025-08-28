const { resolve } = require("node:path");
const { writeFileSync } = require("node:fs");

const basePath = config.basePath;
const loaderPath = resolve(basePath, "loader.mjs")

const filesToLoad = config.files.map((file) => {
    return `await import ("${file}");`
}).join("\n")

writeFileSync(loaderPath, `\
const originalKarmaLoader = window.__karma__.loaded
window.__karma__.loaded = () => {}

${filesToLoad}

originalKarmaLoader.call(window.__karma__)
`)

config.files.push(loaderPath);
config.preprocessors[loaderPath] = ["webpack"]