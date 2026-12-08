import { defineConfig } from "cypress";

export default defineConfig({
  e2e: {
    // Base URL for your application
    baseUrl: 'http://localhost:5173',

    // Viewport settings
    viewportWidth: 1280,
    viewportHeight: 720,

    // Default command timeout
    defaultCommandTimeout: 5000,

    // Environment variables can be set here or in cypress.env.json
    // Note: DO NOT commit credentials to version control
    // Instead, set them via:
    // 1. cypress.env.json - RECOMMENDED for local development
    // 2. System environment variables - RECOMMENDED for CI/CD pipelines
    // 3. Command line: CYPRESS_APP_IBMI_USERNAME=user CYPRESS_APP_IBMI_PASSWORD=pass npx cypress run
    env: {
      // APP_IBMI_USERNAME: '', // Set via cypress.env.json or environment variables
      // APP_IBMI_PASSWORD: '', // Set via cypress.env.json or environment variables
    },

    async setupNodeEvents(_on, config) {
      // Load IBM i credentials with fallback: cypress.env.json → environment variables
      const getCredential = (name: string) => {
        const configVal = config.env[name]?.trim();
        const envVal = process.env[name]?.trim();

        if (configVal) {
          console.log(`Using ${name} from cypress.env.json`);
          return configVal;
        }
        if (envVal) {
          console.log(`Using ${name} from environment variable`);
          return envVal;
        }
        throw new Error(
          `${name} is required. Set via cypress.env.json or environment variable.`
        );
      };

      const username = getCredential('APP_IBMI_USERNAME');
      const password = getCredential('APP_IBMI_PASSWORD');

      config.env.APP_IBMI_USERNAME = username;
      config.env.APP_IBMI_PASSWORD = password;

      // Pre-flight: verify credentials against the backend BEFORE any spec runs.
      // A single failed attempt here aborts the entire run, preventing repeated IBM i
      // signon attempts across spec files that would trigger QMAXSIGN profile lockout.
      const backendUrl = (config.env.BACKEND_URL ?? process.env.BACKEND_URL ?? 'http://localhost:8028').trim();
      const backendApiPath = (config.env.BACKEND_API_PATH ?? process.env.BACKEND_API_PATH ?? 'api/v1').trim();
      const authUrl = `${backendUrl}/${backendApiPath}/authenticate`;

      console.log(`Pre-flight: verifying IBM i credentials against ${authUrl}`);

      let response: Response;
      try {
        response = await fetch(authUrl, {
          headers: {
            'Authorization': `Basic ${Buffer.from(`${username}:${password}`).toString('base64')}`,
          },
        });
      } catch (err) {
        throw new Error(
          `Backend unreachable at ${backendUrl}. ` +
          `Ensure the backend is running before starting Cypress.\n${err}`
        );
      }

      if (!response.ok) {
        throw new Error(
          `IBM i credentials are incorrect (HTTP ${response.status}). ` +
          `Cypress run aborted to prevent IBM i profile lockout (QMAXSIGN). ` +
          `Verify APP_IBMI_USERNAME and APP_IBMI_PASSWORD before re-running.`
        );
      }

      console.log('Pre-flight: IBM i credentials verified successfully.');
      return config;
    },
  },
});
