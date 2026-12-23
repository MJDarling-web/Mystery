# MysteryCode (name in progress)
_Welcome to the Murder Mystery web party game, MysteryCode, an interactive storytelling and deduction app where players step into a world of secrets, suspects, and suspense. The goal is simple: uncover the truth behind a mysterious crime by collecting clues, interrogating characters, and piecing together the story. It’s designed to let players explore the story details, track evidence, and solve the mystery, while admin can create and manage new mysteries, characters, and plotlines._

Site Link hosted on Render: https://mystery-app-7u3j.onrender.com/
<details>
  <summary><b>Technology used</b></summary>

- JSP/Servlet with Hibernate for front end
- Java 11 for backend application development
- PostgreSQL through Supabase for storing game details (free unlike AWS)
- Supabase Auth for admin sign-in
- Git and GitHub for version control
- Maven and for dependency management and builds
- JUnit for testing
- Open-Meteo
</details>

### Admin authentication (Supabase)

The admin login uses Supabase Auth email/password sign-in. It verifies the returned
access token with Supabase, then grants the app's servlet session only to user IDs
in a server-side allowlist. Keep public sign-ups disabled; create admin accounts
in Supabase and confirm their email addresses before they sign in.

Configure these environment variables for the Tomcat run configuration:

```text
SUPABASE_URL=https://<project-ref>.supabase.co
SUPABASE_ANON_KEY=<Supabase publishable key or legacy anon key>
SUPABASE_ADMIN_USER_IDS=<admin-user-uuid>[,<another-admin-user-uuid>]
```

Find each user's UUID under **Supabase Dashboard → Authentication → Users**.
Never put a service-role/secret key in browser code or commit it. The optional
`SUPABASE_STORAGE_SECRET_KEY` is used only by the server to upload story images;
configure it as a secret in the hosting provider or local Tomcat environment.
For local development, set environment variables in the IDE's Tomcat run
configuration; do not commit them.

### Character and clue images

Character portraits and clue images can be selected from a device or captured
with its camera. The app uploads JPEG, PNG, GIF, or WebP images up to 5 MB to
Supabase Storage, then saves the public image URL in the existing character or
clue record. Images are player-facing, so create a **public** Supabase Storage
bucket named `story-images`. Add the project's server-side `service_role` key
(not its anon/publishable key) as `SUPABASE_STORAGE_SECRET_KEY` in Render (and
in the local Tomcat environment when developing). This key must remain
server-side and must never be exposed to browser code or committed. Existing
image URL fields remain available as an alternative to uploading.

This password sign-in flow does not redirect through Supabase, so it does not
need `http://localhost:3000` or an OAuth callback URL. Supabase's Site URL and
Redirect URLs matter if you enable email-link/password-reset flows or OAuth later;
then set them to the actual app URL (including its Tomcat context path), and add
the production HTTPS URL when deployed. `hibernate.properties` is separate and
contains the local PostgreSQL connection settings used by Hibernate.

### Live game sessions

Stories are reusable templates. From the host dashboard, start a game to create
a separate live session and share its generated eight-character game code with
players. The host can select that game's active scene; players who join with the
code see the current scene on their dashboard, which refreshes automatically
while open. Revealed clues are shared within a game, not across games using the
same story. Hosts can reset a game (clears its revealed clues and active scene,
keeping the code) or delete it (invalidates the code but preserves the story).
For an existing database, apply `dba/game_session_migration.sql` if the
`game_session` table has not been created, then apply
`dba/game_clue_migration.sql` and `dba/game_player_migration.sql` before
deploying this update. Previously revealed clues stored on story templates are
not migrated into games, so games start with no clues revealed after this
update. The complete setup script `dba/postgres.sql` includes these tables, but
drops and recreates the schema.

### Player characters and notes

After joining a live game, each player selects a character. That character
selection identifies the player's profile for that game, and notes are stored
separately for each game and character. To resume on another device, join with
the game code and select the same character. Because players do not have
separate accounts or private access codes, anyone who knows the game code can
select a character and view or edit that character's notes; use one character
per player.

The player table is added by `dba/game_player_migration.sql`; see the live game
setup instructions above.

### Weather-based game introduction

Stories can include an optional weather location (city and region). When a host
starts a game, the app uses Open-Meteo's free geocoding and current-weather APIs
to create and save an atmospheric introduction for that specific game. Existing
stories need a weather location added through Edit to enable the introduction.
Apply `dba/weather_dialogue_migration.sql` to an existing database before
deploying. If the location is blank or weather lookup fails, the game still
starts and the player dashboard explains why a weather introduction is missing.
The player dashboard attributes current weather data to Open-Meteo.

### Mobile-friendly admin pages

The host dashboard, story creation and review flows, and admin sign-in use a
shared responsive layout with touch-sized controls and story lists that stack
into readable cards on narrow screens.

### Hosting and production configuration

The app can be built as a Docker image with `docker build -t mystery .`. The
image runs the WAR at the root URL on port 8080. Configure these environment
variables in the hosting provider (do not put credentials in the image):

```text
MYSTERY_DB_URL=jdbc:postgresql://<host>:<port>/<database>?sslmode=require
MYSTERY_DB_USERNAME=<database-user>
MYSTERY_DB_PASSWORD=<database-password>
SUPABASE_URL=https://<project-ref>.supabase.co
SUPABASE_ANON_KEY=<publishable-or-legacy-anon-key>
SUPABASE_STORAGE_SECRET_KEY=<server-side-storage-secret>
SUPABASE_ADMIN_USER_IDS=<admin-user-uuid>[,<another-admin-user-uuid>]
```

Keep the database on a persistent managed PostgreSQL service and apply the SQL
migrations in `dba/` before the first deployment; Hibernate is configured to
validate the schema, not create it. The container logs to stdout and rotates
application logs in Tomcat's `logs/` directory. Choose a hosting provider and
deploy the image there to make the app publicly available; the Docker image
does not deploy itself.

For Render, connect this GitHub repository and create a Blueprint from
`render.yaml`. Enter the prompted database and Supabase values as secrets,
deploy, then use the generated HTTPS URL to test player joining, clue scans,
weather lookup, and admin sign-in. The free web service can sleep while idle;
upgrade its plan if it needs to stay warm. Render provides HTTPS and the
container entrypoint binds Tomcat to Render's assigned `PORT`.

To run the image locally, provide the same environment variables and map
container port 8080 to a local port, for example:

```sh
docker run --rm -p 8080:8080 --env-file .env mystery
```

Keep `.env` out of source control.

### Error logging

Unexpected servlet failures are logged with a per-request ID, method, and path.
The response includes the same `X-Request-ID` and shows a generic error page
instead of exception details. Log4j2 writes to container stdout and a rolling
file; use the hosting provider's log viewer for deployed instances.

### Story idea prompt helper

The first story-creation step includes a prompt helper that turns a host's
genre, setting, tone, and twist ideas into a structured prompt for an AI writing
tool. It does not call an AI provider or send story ideas outside the app; the
host copies the prompt into their preferred AI tool and can then use its output
to fill in the story form.

### QR clue sharing

The host dashboard can show locally generated QR codes for each clue in a live
game. Scanning a code opens a confirmation page, and confirming reveals that
clue to everyone in the game. QR images are generated by the app and do not
send clue or game information to an external QR service.

### Problem Statement: 
Have you ever hosted a murder mystery party before? They are quite fun, but managing to keep everyone on track with the story and having all the information easy to view for every player while also hosting and playing a character, albiet a dead one usually, is a lot of moving parts. Players will often forget character details of other players, miss out on new clues discovered, and forget to make their final guess at the end of the game. 

### Proposed Solution:
A murder mystery web app for all to use, where players can view the story, characters, and clues without raising suspicion when they forget crucial details and have to ask questions. The host will be able to create new games with details such as the story, setting, scenes, characters, and clues. As well as delete and edit details of existing stories. 

### Key features of this app:
* Players: Join a story, explore scenes, and uncover clues.
* Admins: Create and manage stories, characters, clues, and scenes. 
* Database-powered: Stories and characters are stored dynamically with Hibernate & PostgreSQL.
* Web-friendly: Built with JSP, Servlets, and styled for desktop & mobile play.
* API use: (braining storming atm) 
  * Weather api for story in game play with current weather.
  * Random story generator API.
  * QR code instead of pin for uploading a found clue.
  * Riddles API for players to solve before moving onto the next scene.

### User stories

#### Player User Stories
1. As a player I want to see my character profile so I need to have a character page with my bio, traits, and avatar.
2. As a player I want to see other characters so I need to have a list of characters with their details and relationships to the main character.
3. As a player I want to view the story in one central place so I need to have a story hub that shows the plot and current scenes.
4. As a player I want to view all discovered clues together so I need to have a clues hub that displays clue images and details.
5. As a player I want to be prompted to introduce myself at the start so I need to have a meet & greet prompt or scene to introduce myself.
6. As a player I want to make my final guess at the end so I need to have an accusation form to submit who I think the murderer is and why.
7. As a player I want to enter a clue by ID so I need to have a text box where I can punch in a clue code and reveal it for everyone.

#### Host/Admin User Stories
1. As the admin player I want to create new stories so I need to have a story builder with title, setting, and plot fields, as well as characters, clues, and scenes.\
2. As the admin/host I may need to edit the stories, clues, scenes, and characters, so I need to be able to edit, delete, and update stories that already exist.
3. As the host I want to be able to upload pictures of the hosts characters, either generate photos from an AI prompt or pictures of the actual players. And if that's not an option have photos to choose from for character profiles.
4. As the admin player I want to deploy clues manually if players can’t find some clues, so I need to have a system to display a clue for all players during the game without a player submitting the clue ID.
5. As the admin player I want to control story progression, so I need to have a way to lock/unlock scenes based on timing, player actions, button push notification.
6. As the admin player I want to review player guesses so I need to have a dashboard that shows all final accusations side by side. 
7. As the admin player I want to track overall game activity so I need to have an analytics panel showing clue unlocks, scene progression, and player engagement, and winners of the game. 
8. _A stretch:_ As an uncreative host, I want AI to generate a short story prompt for me and then I can fill in the details and take what I like when creating a new story.
9. API - As a host I want real time weather while playing the game to be incorporated somehow.

### Home Page/Index Page
![Index](/DesignDocs/Home_page.png)

#### Page Designs - Player Pages
![Player game lookup](/DesignDocs/Player_Game_Lookup.png)
![Player Welcome to game](/DesignDocs/Player_Welcome_To_Game.png)
![Player Clues Found Enter](/DesignDocs/Player_Submit_Found_Clue.png)
![Player_Submit_Mystery_Guess.png](DesignDocs/Player_Submit_Mystery_Guess.png)
![Player_Character_Page.png](DesignDocs/Player_Character_Page.png)

#### Page Designs - Host Pages
![Host_Login](/DesignDocs/Host_Login.png)
![Host_Stories](/DesignDocs/Host_AdminDashboard.png)
![Host_New_Story](/DesignDocs/Host_New_Story.png)
![Host_Create_Characters](DesignDocs/Host_Create_Characters.png)
![Host_New_Scenes](DesignDocs/Host_New_Scenes.png)
![Host_New_Clues](DesignDocs/Host_New_Clues.png)
![Host_Finished_Edit_Story](DesignDocs/Host_Finished_Edit_Story.png)









#### Page Designs - Host Pages 
![Sign in page](/DesignDocs/Host_Login.png)
