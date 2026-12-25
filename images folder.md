Your `docs` folder currently contains only `api-scenarios.md` and `framework-structure.md`, so the `images` subfolder does not exist yet[cite: 1]. Create a new subfolder named **`images`** inside your existing **`docs`** folder so the exact local path is:

`E:\QA-Automation\Frameworks\RestAssured-Automation\docs\images\`[cite: 1, 2]

Place both screenshot `.png` files directly inside that folder so they match the relative links in your `Visual Preview` section[cite: 2]:

```text
RestAssured-Automation/
├── README.md
└── docs/
    ├── api-scenarios.md
    ├── framework-structure.md
    └── images/                        <-- Create this folder
        ├── extent-dashboard.png       <-- Add screenshot 1 here
        └── api-failure-evidence.png   <-- Add screenshot 2 here
```

Using relative paths like `docs/images/extent-dashboard.png` (without a leading drive letter) ensures the images render reliably in VS Code, on GitHub, and on your live GitHub Pages site.

1. **Create the images folder inside docs:** 1 min.
In the VS Code Explorer sidebar, right-click the existing `docs` folder, choose **New Folder**, and type `images` in all lowercase (GitHub and GitHub Pages paths are case-sensitive).
    *Verification:* A new `images` folder appears directly under `docs` alongside `api-scenarios.md` and `framework-structure.md`.

2. **Save both PNG screenshots into docs/images:** 2 min.
Open `reports/restassured/AutomationReport.html` in your browser to capture your Extent dashboard screenshot (and a failure diagnostic or test detail view), then save or move both images into `E:\QA-Automation\Frameworks\RestAssured-Automation\docs\images\` named `extent-dashboard.png` and `api-failure-evidence.png`.
    *Verification:* Expanding `docs/images` in VS Code Explorer lists both `.png` files with exact lowercase spelling and no spaces.

3. **Uncomment the Visual Preview table in README.md:** 1 min.
Switch `README.md` to plain text editor mode if your current viewer displays HTML comments inside a shaded gray box, remove the comment wrapper lines around the table, and replace the section with the clean Markdown snippet below.
    *Verification:* The VS Code Markdown preview displays both screenshots side by side inside a two-column table with no gray comment block or broken-image icon.

4. **Stage, commit, and push the new images folder:** 2 min.
Open the **Source Control** tab in VS Code (left sidebar), verify that `README.md`, `docs/images/extent-dashboard.png`, and `docs/images/api-failure-evidence.png` are staged, then commit and push to your GitHub Pages branch.
    *Verification:* After waiting 1 to 2 minutes and refreshing your live GitHub Pages site, both images load inside the `Visual Preview` section.

### Clean `Visual Preview` Markdown (Replace the Commented Block)

```markdown
## Visual Preview

| Extent Spark Executive Dashboard | Automated Failure Request/Response Evidence |
|---|---|
| ![Extent Report Dashboard](docs/images/extent-dashboard.png) | ![API Failure Evidence](docs/images/api-failure-evidence.png) |

*Live interactive HTML reports are linked in the **Live Verification & Execution Snapshot** table above.*
```

If you would rather display a different visual (such as your Jenkins pipeline stages or Newman report summary) instead of the failure evidence view, save that PNG inside the same `docs/images/` folder and update the matching column header and filename in the table above.