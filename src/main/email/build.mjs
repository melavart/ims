import juice from "juice";
import * as fs from "node:fs";

const templateDir = "./templates/";
const stylesheetPath = "./templates/style.css";

const outputDir = "../resources/email-templates/";
import { fileURLToPath } from "url";

/**
 *
 * @param {string} srcDir
 * @param {string} dstDir
 * @param {string} stylePath
 * @return {void}
 */
function buildTemplates(srcDir, dstDir, stylePath) {

    // check if the dst dir exists
    if (!fs.existsSync(dstDir)) {
        fs.mkdirSync(dstDir);
    }

    // get the css and files in the src folder
    let css = fs.readFileSync(stylePath).toString();
    let files = fs.readdirSync(srcDir);

    // build all HTML files with the provided css
    files.forEach(file => {
        // only build html files
        if (!file.endsWith(".html")) return;
        console.info(`Building '${file}'...`);

        try {
            let html = fs.readFileSync(templateDir + file).toString();
            let inlineContent = juice.inlineContent(html, css);
            fs.writeFileSync(dstDir + file, inlineContent);
        } catch (e) {
            console.error(`Something went wrong while building '${file}'`, e)
            return;
        }

        console.info(`Successfully build '${file}'.`)
    });
}



// something equivalent to python's __name__=="__main__"
if (process.argv[1] === fileURLToPath(import.meta.url)) {
    console.info("Building the HTML Email templates...");
    buildTemplates(templateDir, outputDir, stylesheetPath);
}

