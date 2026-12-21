const fileBaseEl = document.getElementById("fileBase");
const displayNameEl = document.getElementById("displayName");
const durationSecEl = document.getElementById("durationSec");
const comparatorOutEl = document.getElementById("comparatorOut");
const enableRecipeEl = document.getElementById("enableRecipe");
const recipeSectionEl = document.getElementById("recipeSection");
const slotInputs = Array.from(document.querySelectorAll("#craftGrid input"));
const dropsListEl = document.getElementById("dropsList");
const jsonPreviewEl = document.getElementById("jsonPreview");
const targetFilenameEl = document.getElementById("targetFilename");

function addDropRow(entity = "minecraft:creeper", chance = 10) {
  const row = document.createElement("div");
  row.className = "drop-row";

  const entityInput = document.createElement("input");
  entityInput.type = "text";
  entityInput.className = "drop-entity";
  entityInput.value = entity;
  entityInput.placeholder = "e.g. minecraft:creeper or all";

  const chanceInput = document.createElement("input");
  chanceInput.type = "number";
  chanceInput.className = "drop-chance";
  chanceInput.value = String(chance);
  chanceInput.min = "1";
  chanceInput.max = "100";
  chanceInput.title = "Drop chance %";

  const removeBtn = document.createElement("button");
  removeBtn.type = "button";
  removeBtn.className = "danger";
  removeBtn.title = "Remove";
  removeBtn.textContent = "X";

  removeBtn.addEventListener("click", () => {
    row.remove();
    updateJson();
  });

  entityInput.addEventListener("input", updateJson);
  chanceInput.addEventListener("input", updateJson);

  row.appendChild(entityInput);
  row.appendChild(chanceInput);
  row.appendChild(removeBtn);
  dropsListEl.appendChild(row);
  updateJson();
}

function buildRecipeObject() {
  if (!enableRecipeEl.checked) return null;

  const letters = "ABCDEFGHI";
  const itemToChar = new Map();
  const key = {};
  const rows = [];
  let hasAnyItem = false;

  for (let r = 0; r !== 3; r++) {
    let rowStr = "";
    for (let c = 0; c !== 3; c++) {
      const val = slotInputs[r * 3 + c].value.trim();
      if (!val) {
        rowStr += " ";
      } else {
        hasAnyItem = true;
        if (!itemToChar.has(val)) {
          const ch = letters[itemToChar.size];
          itemToChar.set(val, ch);
          key[ch] = val;
        }
        rowStr += itemToChar.get(val);
      }
    }
    rows.push(rowStr);
  }

  if (!hasAnyItem) return null;
  return { pattern: rows, key: key };
}

function updateJson() {
  recipeSectionEl.style.display = enableRecipeEl.checked ? "block" : "none";

  const rawBase = fileBaseEl.value.trim() || "custom_disc";
  targetFilenameEl.textContent = rawBase + ".json";

  const drops = [];
  document.querySelectorAll(".drop-row").forEach(row => {
    const entity = row.querySelector(".drop-entity").value.trim();
    const chance = parseInt(row.querySelector(".drop-chance").value, 10);
    if (entity && !isNaN(chance) && chance > 0) {
      drops.push({ entity: entity, chance: Math.min(100, Math.max(1, chance)) });
    }
  });

  const data = {
    display_name: displayNameEl.value.trim() || rawBase,
    duration_seconds: Math.max(1, parseInt(durationSecEl.value, 10) || 180),
    comparator_output: Math.min(15, Math.max(1, parseInt(comparatorOutEl.value, 10) || 1)),
    drops: drops
  };

  const recipe = buildRecipeObject();
  if (recipe) {
    data.recipe = recipe;
  }

  jsonPreviewEl.textContent = JSON.stringify(data, null, 2);
}

[fileBaseEl, displayNameEl, durationSecEl, comparatorOutEl, enableRecipeEl].forEach(el => {
  el.addEventListener("input", updateJson);
  el.addEventListener("change", updateJson);
});

slotInputs.forEach(inp => inp.addEventListener("input", updateJson));

document.getElementById("clearGridBtn").addEventListener("click", () => {
  slotInputs.forEach(inp => { inp.value = ""; });
  updateJson();
});

document.getElementById("addDropBtn").addEventListener("click", () => addDropRow("", 10));

document.getElementById("copyBtn").addEventListener("click", () => {
  navigator.clipboard.writeText(jsonPreviewEl.textContent);
  const btn = document.getElementById("copyBtn");
  btn.textContent = "Copied!";
  setTimeout(() => { btn.textContent = "Copy JSON"; }, 1400);
});

document.getElementById("downloadBtn").addEventListener("click", () => {
  const blob = new Blob([jsonPreviewEl.textContent + "\n"], { type: "application/json" });
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = targetFilenameEl.textContent;
  a.click();
  URL.revokeObjectURL(url);
});

addDropRow("minecraft:ender_dragon", 100);
