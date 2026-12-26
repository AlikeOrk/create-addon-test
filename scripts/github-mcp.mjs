#!/usr/bin/env node
// Launches the local GitHub MCP server using the GitHub token already stored
// in the OS credential manager (via `git credential fill`).
// Nothing is written to disk; the token is only passed to the child process env.
//
// Usage:
//   node scripts/github-mcp.mjs           start the MCP server (stdio)
//   node scripts/github-mcp.mjs --check   verify credentials against the GitHub API
//
// Env overrides:
//   GITHUB_MCP_TOKEN        explicit token (takes precedence)
//   GITHUB_MCP_READ_ONLY    "0" to allow write tools; read-only by default

import { execFileSync, spawn } from "node:child_process";
import { existsSync } from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const exe = path.join(root, "tools", "github-mcp-server", "github-mcp-server.exe");
const args = process.argv.slice(2);

function findToken() {
  const explicit = (process.env.GITHUB_MCP_TOKEN || "").trim();
  if (explicit) return explicit;

  try {
    const out = execFileSync("git", ["credential", "fill"], {
      input: "protocol=https\nhost=github.com\n\n",
      env: { ...process.env, GIT_TERMINAL_PROMPT: "0" },
      encoding: "utf8",
      stdio: ["pipe", "pipe", "ignore"],
      timeout: 20000,
      windowsHide: true,
    });
    for (const line of out.split(/\r?\n/)) {
      if (line.startsWith("password=")) {
        return line.slice("password=".length).trim();
      }
    }
  } catch {
    // handled by the caller
  }
  return "";
}

const token = findToken();

if (!token) {
  console.error(
    "[github-mcp] No GitHub token found. Store credentials for https://github.com via Git Credential Manager, run `gh auth login`, or set GITHUB_MCP_TOKEN. See docs/MCP.md."
  );
  process.exit(1);
}

if (args.includes("--check")) {
  try {
    const res = await fetch("https://api.github.com/user", {
      headers: {
        Authorization: `Bearer ${token}`,
        Accept: "application/vnd.github+json",
        "User-Agent": "create-addon-starter-github-mcp",
        "X-GitHub-Api-Version": "2022-11-28",
      },
      signal: AbortSignal.timeout(20000),
    });
    if (!res.ok) {
      const status = `${res.status} ${res.statusText || ""}`.trim();
      console.error(`[github-mcp] GitHub API check failed: HTTP ${status}`);
      process.exit(2);
    }
    const user = await res.json();
    const scopes = (res.headers.get("x-oauth-scopes") || "").trim();
    const scopesPart = scopes ? `; token scopes: ${scopes}` : "";
    console.log(`authenticated as ${user.login} (id ${user.id})${scopesPart}`);
    process.exit(0);
  } catch (err) {
    console.error(`[github-mcp] GitHub API check failed: ${err.message}`);
    process.exit(2);
  }
}

if (!existsSync(exe)) {
  console.error("[github-mcp] Missing tools/github-mcp-server/github-mcp-server.exe. See docs/MCP.md.");
  process.exit(1);
}

const mcpArgs = ["stdio", "--toolsets=context,repos,issues,pull_requests,actions"];
if (process.env.GITHUB_MCP_READ_ONLY !== "0") {
  mcpArgs.push("--read-only");
}

const child = spawn(exe, mcpArgs, {
  stdio: "inherit",
  windowsHide: true,
  env: { ...process.env, GITHUB_PERSONAL_ACCESS_TOKEN: token },
});

child.on("error", (err) => {
  console.error(`[github-mcp] Failed to start: ${err.message}`);
  process.exit(1);
});

child.on("exit", (code) => {
  process.exit(code ?? 0);
});

for (const sig of ["SIGINT", "SIGTERM"]) {
  process.on(sig, () => {
    try {
      child.kill(sig);
    } catch {
      // ignore
    }
  });
}

process.on("exit", () => {
  try {
    child.kill();
  } catch {
    // ignore
  }
});
