/* UC18: dependency-free browser client for the existing Spring Boot REST service. */
(() => {
  "use strict";

  const API = "/api/v1/quantities";
  const DEFINITIONS = Object.freeze({
    LENGTH: { label: "Length", units: ["FEET", "INCHES", "YARDS", "CENTIMETERS"], defaults: [1, "FEET", 12, "INCHES"], hint: "A foot equals twelve inches. Try comparing them.", tip: "One foot contains 12 inches, and one yard contains 3 feet. Use our converter for the rest." },
    WEIGHT: { label: "Weight", units: ["KILOGRAM", "GRAM", "POUND"], defaults: [1, "KILOGRAM", 1000, "GRAM"], hint: "One kilogram equals 1,000 grams.", tip: "A pound is approximately 0.453592 kilograms, so conversions are approximate." },
    VOLUME: { label: "Volume", units: ["LITRE", "MILLILITRE", "GALLON"], defaults: [1, "LITRE", 1000, "MILLILITRE"], hint: "One litre equals 1,000 millilitres.", tip: "A US liquid gallon is approximately 3.78541 litres." },
    TEMPERATURE: { label: "Temperature", units: ["CELSIUS", "FAHRENHEIT", "KELVIN"], defaults: [0, "CELSIUS", 32, "FAHRENHEIT"], hint: "Only comparison and conversion are supported for absolute temperatures.", tip: "Water freezes at 0°C, 32°F, or 273.15 K. Absolute-temperature arithmetic is intentionally unsupported." }
  });

  const el = (id) => document.getElementById(id);
  const category = el("category");
  const tabs = Array.from(document.querySelectorAll("[data-operation]"));
  const firstValue = el("first-value");
  const secondValue = el("second-value");
  const firstUnit = el("first-unit");
  const secondUnit = el("second-unit");
  const targetUnit = el("target-unit");
  const targetSection = el("target-section");
  const secondOperand = el("second-operand");
  const separator = el("operand-separator");
  const symbol = el("operation-symbol");
  const form = el("measurement-form");
  const calculate = el("calculate-button");
  const errorElement = el("form-error");
  const resultBody = el("result-body");
  const resultStatus = el("result-status");
  const historyRows = el("history-rows");
  const historySummary = el("history-summary");
  let operation = "compare";
  let busy = false;

  const symbols = {compare: "=", convert: "↔", add: "+", subtract: "−", divide: "÷"};
  const labels = {compare: "Compare quantities", convert: "Convert measurement", add: "Add quantities", subtract: "Subtract quantities", divide: "Divide quantities"};
  const prettyUnits = {FEET: "feet", INCHES: "inches", YARDS: "yards", CENTIMETERS: "cm", KILOGRAM: "kg", GRAM: "g", POUND: "lb", LITRE: "L", MILLILITRE: "mL", GALLON: "gal", CELSIUS: "°C", FAHRENHEIT: "°F", KELVIN: "K"};
  const nf = new Intl.NumberFormat("en-US", {maximumFractionDigits: 7});

  function node(tag, className, value) {
    const item = document.createElement(tag);
    if (className) item.className = className;
    if (value !== undefined) item.textContent = String(value);
    return item;
  }
  function pretty(unit) { return prettyUnits[unit] || unit || ""; }
  function number(value) { return nf.format(value); }
  function setOptions(select, units, selected) {
    select.replaceChildren();
    units.forEach((unit) => {
      const option = document.createElement("option");
      option.value = unit;
      option.textContent = unit.charAt(0) + unit.slice(1).toLowerCase().replaceAll("_", " ");
      option.selected = selected === unit;
      select.append(option);
    });
  }
  function messageError(message) {
    errorElement.textContent = message || "";
    errorElement.hidden = !message;
  }
  function setCategory() {
    const def = DEFINITIONS[category.value];
    firstValue.value = def.defaults[0];
    secondValue.value = def.defaults[2];
    setOptions(firstUnit, def.units, def.defaults[1]);
    setOptions(secondUnit, def.units, def.defaults[3]);
    setOptions(targetUnit, def.units, def.defaults[1]);
    el("category-note").textContent = def.hint;
    el("guide-tip").textContent = def.tip;
    if (category.value === "TEMPERATURE" && !["compare", "convert"].includes(operation)) operation = "convert";
    updateOperation();
  }
  function updateOperation() {
    const isConvert = operation === "convert";
    const isCompare = operation === "compare";
    const isDivide = operation === "divide";
    const isTemperature = category.value === "TEMPERATURE";
    tabs.forEach((tab) => {
      const disabled = isTemperature && !["compare", "convert"].includes(tab.dataset.operation);
      tab.disabled = disabled;
      tab.title = disabled ? "Absolute-temperature arithmetic is unavailable" : "";
      const active = tab.dataset.operation === operation;
      tab.classList.toggle("active", active);
      tab.setAttribute("aria-pressed", String(active));
      tab.setAttribute("aria-disabled", String(disabled));
    });
    secondOperand.hidden = isConvert;
    secondValue.required = !isConvert;
    separator.hidden = isConvert;
    symbol.textContent = symbols[operation];
    targetSection.hidden = isCompare || isDivide;
    el("calculate-label").textContent = labels[operation];
    el("first-operand").querySelector("label").textContent = isConvert ? "Measurement to convert" : "First measurement";
    const optionalHint = isTemperature ? " Absolute temperatures only support comparison and conversion." : "";
    el("category-note").textContent = DEFINITIONS[category.value].hint + optionalHint;
    messageError("");
  }
  function parseFinite(input) {
    const raw = input.value.trim();
    if (!raw) throw new Error("Please enter a value for each measurement.");
    const parsed = Number(raw);
    if (!Number.isFinite(parsed)) throw new Error("Measurements must be finite numbers.");
    return parsed;
  }
  function payload() {
    const measurementType = category.value;
    const request = {
      thisQuantityDTO: {value: parseFinite(firstValue), unit: firstUnit.value, measurementType}
    };
    if (operation !== "convert") {
      request.thatQuantityDTO = {value: parseFinite(secondValue), unit: secondUnit.value, measurementType};
    }
    if (!["compare", "divide"].includes(operation)) request.targetUnit = targetUnit.value;
    return request;
  }
  async function jsonRequest(path, init = {}) {
    const response = await fetch(API + path, {headers: {Accept: "application/json", ...init.headers}, ...init});
    let data;
    try { data = await response.json(); } catch (_) { throw new Error("The server returned an unreadable response."); }
    if (!response.ok || (data && data.error === true)) {
      throw new Error((data && (data.errorMessage || data.message)) || "Request failed (" + response.status + ").");
    }
    return data;
  }
  function displayResult(data, request) {
    const result = node("div", "result-output");
    const lead = node("p", "eyebrow", "MEASUREMENT COMPLETE");
    result.append(lead);
    if (operation === "compare") {
      const equal = data.resultString === "true";
      result.append(node("div", "result-value " + (equal ? "result-success" : ""), equal ? "Equal" : "Not equal"));
      result.append(node("p", "result-detail",
        number(request.thisQuantityDTO.value) + " " + pretty(request.thisQuantityDTO.unit) +
        " and " + number(request.thatQuantityDTO.value) + " " + pretty(request.thatQuantityDTO.unit) +
        (equal ? " represent the same measurement." : " represent different measurements.")));
    } else {
      result.append(node("div", "result-value", data.resultValue == null ? "—" : number(data.resultValue)));
      if (operation === "divide") {
        result.append(node("div", "result-unit", "unitless ratio"));
      } else {
        result.append(node("div", "result-unit", pretty(data.resultUnit || targetUnit.value)));
      }
      result.append(node("p", "result-detail",
        operation === "convert"
          ? number(request.thisQuantityDTO.value) + " " + pretty(request.thisQuantityDTO.unit) + " converted to " + pretty(data.resultUnit || targetUnit.value)
          : number(request.thisQuantityDTO.value) + " " + pretty(request.thisQuantityDTO.unit) + " " + symbols[operation] + " " + number(request.thatQuantityDTO.value) + " " + pretty(request.thatQuantityDTO.unit)));
    }
    resultBody.replaceChildren(result);
    resultStatus.textContent = "Calculated";
  }
  function displayFailure(reason) {
    const panel = node("div");
    panel.append(node("div", "result-value", "Not available"));
    panel.append(node("p", "result-error", reason));
    resultBody.replaceChildren(panel);
    resultStatus.textContent = "Error";
  }
  function cell(row, value, className) {
    const td = node("td", className, value);
    row.append(td);
    return td;
  }
  function describe(row) {
    if (row.thisValue == null) return "—";
    const first = number(row.thisValue) + " " + pretty(row.thisUnit);
    const second = row.thatValue != null ? " · " + number(row.thatValue) + " " + pretty(row.thatUnit) : "";
    return first + second;
  }
  function describeResult(row) {
    if (row.error) return row.errorMessage || "Invalid operation";
    if (row.resultString != null) return row.resultString === "true" ? "Equal" : "Not equal";
    if (row.resultValue == null) return "—";
    return number(row.resultValue) + (row.resultUnit ? " " + pretty(row.resultUnit) : " (ratio)");
  }
  function timeLabel(value) {
    if (!value) return "—";
    const date = new Date(value);
    return Number.isNaN(date.getTime()) ? "—" : new Intl.DateTimeFormat(undefined, {dateStyle:"medium",timeStyle:"short"}).format(date);
  }
  async function refreshHistory() {
    try {
      const history = await jsonRequest("/history");
      if (!Array.isArray(history)) throw new Error("Invalid history response.");
      historyRows.replaceChildren();
      history.slice(-8).reverse().forEach((record) => {
        const row = node("tr");
        const op = cell(row, "");
        op.append(node("span", "history-operation" + (record.error ? " failed" : ""), record.operation || "UNKNOWN"));
        cell(row, describe(record), "history-strong");
        cell(row, describeResult(record), record.error ? "" : "history-strong");
        cell(row, timeLabel(record.createdAt));
        historyRows.append(row);
      });
      if (!history.length) {
        const tr = node("tr");
        const td = cell(tr, "No calculations yet. Your first result will appear here.", "table-empty");
        td.colSpan = 4;
        historyRows.append(tr);
      }
      historySummary.textContent = history.length + " saved " + (history.length === 1 ? "operation" : "operations");
    } catch (error) {
      const tr = node("tr");
      const td = cell(tr, "History unavailable: " + (error.message || "Connection failed"), "table-empty");
      td.colSpan = 4;
      historyRows.replaceChildren(tr);
      historySummary.textContent = "Could not load history";
    }
  }
  async function checkHealth() {
    const status = el("server-status");
    const label = el("server-label");
    try {
      const response = await fetch("/actuator/health", {headers: {Accept:"application/json"}});
      if (!response.ok) throw new Error("Server unavailable");
      const health = await response.json();
      if (health.status !== "UP") throw new Error("Server unavailable");
      status.classList.remove("offline");
      status.classList.add("online");
      label.textContent = "API connected";
    } catch (_) {
      status.classList.remove("online");
      status.classList.add("offline");
      label.textContent = "API unavailable";
    }
  }
  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (busy) return;
    messageError("");
    let request;
    try { request = payload(); } catch (error) { messageError(error.message); return; }
    busy = true;
    calculate.disabled = true;
    resultStatus.textContent = "Calculating";
    el("calculate-label").textContent = "Calculating…";
    try {
      const data = await jsonRequest("/" + operation, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(request)
      });
      displayResult(data, request);
      await refreshHistory();
      void checkHealth();
    } catch (error) {
      const reason = error.message === "Failed to fetch" ? "Unable to connect to the REST API. Start Spring Boot and try again." : error.message;
      messageError(reason);
      displayFailure(reason);
      void refreshHistory();
      void checkHealth();
    } finally {
      busy = false;
      calculate.disabled = false;
      el("calculate-label").textContent = labels[operation];
    }
  });
  tabs.forEach((tab) => tab.addEventListener("click", () => {
    if (tab.disabled) return;
    operation = tab.dataset.operation;
    updateOperation();
  }));
  category.addEventListener("change", setCategory);
  firstUnit.addEventListener("change", () => {
    if (!targetSection.hidden) targetUnit.value = firstUnit.value;
  });
  el("refresh-history").addEventListener("click", () => void refreshHistory());
  setCategory();
  void checkHealth();
  void refreshHistory();
})();
