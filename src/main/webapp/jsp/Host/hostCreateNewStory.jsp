<%--
  Created by IntelliJ IDEA.
  User: micahdarling
  Date: 8/4/25
  Time: 9:27 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@include file="../taglib.jsp" %>
<html>
<head>
    <title>Host Create New Story</title>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <link rel="stylesheet" href="<c:url value='/style/main.css'/>" type="text/css" />
</head>

<body class="host">
<%@include file="/jsp/hostHeader.jsp" %>

<main class="page-main">
    <div class="container">
        <h1>New Story: Part 1/4</h1>
        <details class="story-prompt-toggle">
            <summary>Story idea prompt helper</summary>
            <section class="story-form-card" aria-label="Story idea prompt helper">
            <p>Shape a prompt with your ideas, copy it, and bring it to your preferred AI tool to build on. This helper does not send your ideas to an AI service.</p>
            <form id="story-prompt-form">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>" />
                <label for="prompt-genre">Genre</label>
                <input id="prompt-genre" name="genre" type="text" maxlength="200" placeholder="Cozy mystery, noir, gothic" />

                <label for="prompt-setting">Setting</label>
                <input id="prompt-setting" name="setting" type="text" maxlength="200" placeholder="A remote island hotel in winter" />

                <label for="prompt-tone">Tone</label>
                <input id="prompt-tone" name="tone" type="text" maxlength="200" placeholder="Playful, eerie, elegant" />

                <label for="prompt-secret">Secret or twist to explore</label>
                <textarea id="prompt-secret" name="centralSecret" maxlength="200" rows="2"
                          placeholder="A clue suggests the victim planned their own disappearance"></textarea>

                <button class="btn-primary" id="build-story-prompt" type="submit">Build my AI prompt</button>
                <p id="story-prompt-status" role="status" aria-live="polite"></p>
                <label for="story-prompt-output">Ready-to-copy prompt</label>
                <textarea id="story-prompt-output" rows="12" readonly></textarea>
                <button class="btn" id="copy-story-prompt" type="button" disabled>Copy prompt</button>
            </form>
            </section>
        </details>

        <!-- Update forwarding to part 2 scene creation and save info in session -->
        <form class="story-form-card" method="post" action="<c:url value='/Host/hostCreateNewStory'/>">
        <label for="title">Title</label>
        <input id="title" name="title" type="text" placeholder="Ex: A Night To Remember" required >

            <label for="description">Description</label>
            <textarea id="description" name="description" rows="5"
                      placeholder="Ex: Dinner party with the very fancy and rich Mr. Schmuckers"></textarea>

            <label for="setting">Setting (such as location)</label>
            <input id="setting" name="setting" type="text"
                   placeholder="Ex: 101 Main St - Schmuckers Manor" />

            <label for="weatherLocation">Weather location (city and region)</label>
            <input id="weatherLocation" name="weatherLocation" type="text"
                   maxlength="100" placeholder="Ex: Portland, Oregon" />

            <button class="btn-primary" type="submit">Next</button>

        </form>
    </div>
</main>

<script>
    (function () {
        const form = document.getElementById("story-prompt-form");
        const output = document.getElementById("story-prompt-output");
        const status = document.getElementById("story-prompt-status");
        const copyButton = document.getElementById("copy-story-prompt");

        form.addEventListener("submit", async function (event) {
            event.preventDefault();
            status.textContent = "Building your prompt...";
            copyButton.disabled = true;
            try {
                const response = await fetch("<c:url value='/Host/storyPrompt'/>", {
                    method: "POST",
                    credentials: "same-origin",
                    headers: {"Content-Type": "application/x-www-form-urlencoded;charset=UTF-8"},
                    body: new URLSearchParams(new FormData(form))
                });
                if (!response.ok) {
                    throw new Error("Prompt builder returned HTTP " + response.status);
                }
                const result = await response.json();
                output.value = result.prompt;
                copyButton.disabled = false;
                status.textContent = "Prompt ready. Copy it into your preferred AI tool.";
            } catch (error) {
                console.error("Unable to build story prompt", error);
                status.textContent = "Could not build the prompt. Please try again.";
            }
        });

        copyButton.addEventListener("click", async function () {
            try {
                await navigator.clipboard.writeText(output.value);
                status.textContent = "Prompt copied.";
            } catch (error) {
                output.focus();
                output.select();
                status.textContent = "Select and copy the prompt using your device's copy command.";
            }
        });
    }());
</script>

<%@include file="/jsp/footer.jsp" %>
</body>
</html>