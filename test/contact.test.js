import { test } from "node:test";
import assert from "node:assert/strict";
import { readForm, validate, isBot, notificationText } from "../src/contact.js";

function fd(entries) {
  const f = new FormData();
  for (const [k, v] of entries) f.append(k, v);
  return f;
}

const good = [
  ["name", " Pat Example "],
  ["email", "pat@example.org"],
  ["school", "Example High"],
  ["role", "administrator"],
  ["interests", "clubs"],
  ["interests", "clubs"],
  ["interests", "bogus"],
  ["message", "We run club days with a Google Form."],
];

test("reads and trims the form, dropping unknown and duplicate interests", () => {
  const form = readForm(fd(good));
  assert.equal(form.name, "Pat Example");
  assert.deepEqual(form.interests, ["clubs"]);
  assert.deepEqual(validate(form), {});
});

test("required fields and a bad email are reported", () => {
  const errors = validate(readForm(fd([["email", "not-an-email"]])));
  assert.equal(errors.name, "Please add your name.");
  assert.equal(errors.email, "That email doesn't look quite right.");
  assert.equal(errors.school, "Please add your school or district.");
});

test("an unknown role and an overlong message are rejected", () => {
  const form = { ...readForm(fd(good)), role: "x", message: "a".repeat(4001) };
  const errors = validate(form);
  assert.ok(errors.role);
  assert.ok(errors.message);
});

test("the honeypot flags bots", () => {
  assert.equal(isBot(readForm(fd(good))), false);
  assert.equal(isBot(readForm(fd([...good, ["website", "http://spam.example"]]))), true);
});

test("the notification lists every field", () => {
  const text = notificationText(readForm(fd(good)));
  assert.match(text, /Role: Administrator/);
  assert.match(text, /Interested in: Club Day Scheduler/);
  assert.match(text, /Reply to: pat@example.org/);
});
