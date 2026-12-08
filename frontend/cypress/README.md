# Cypress E2E Testing Configuration

## Authentication Setup

The Cypress tests require IBM i credentials to authenticate against the backend. These credentials can be configured using two methods with automatic fallback support.

### Configuration Methods (Priority Order)

#### 1. cypress.env.json (Recommended for Local Development)

Create a `cypress.env.json` file in the `frontend` directory:

```json
{
  "APP_IBMI_USERNAME": "your-username",
  "APP_IBMI_PASSWORD": "your-password"
}
```

**Benefits:**
- Easy to set up for local development
- Automatically gitignored (won't be committed)
- No need to set environment variables each time


#### 2. System Environment Variables (Recommended for CI/CD)

Set environment variables in your system or CI/CD pipeline:

```bash
# Linux/Mac
export APP_IBMI_USERNAME="your-username"
export APP_IBMI_PASSWORD="your-password"

# Windows (Command Prompt)
set APP_IBMI_USERNAME=your-username
set APP_IBMI_PASSWORD=your-password

# Windows (PowerShell)
$env:APP_IBMI_USERNAME="your-username"
$env:APP_IBMI_PASSWORD="your-password"
```

**Benefits:**
- Ideal for CI/CD pipelines
- No files to manage
- Can be set at system or session level

#### 3. Command Line (Alternative)

Pass credentials directly when running Cypress:

```bash
CYPRESS_APP_IBMI_USERNAME=user CYPRESS_APP_IBMI_PASSWORD=pass npx cypress run
```

### How It Works

The configuration system uses a **fallback mechanism** with the following priority:

1. **First**: Check `cypress.env.json` file
2. **Second**: Check system environment variables
3. **Third**: Throw error if neither is found

The system also validates that:
- Credentials are not empty strings
- Credentials are not just whitespace
- Both username and password are provided

### Running Tests

```bash
# Run all tests (headless)
npm run test:e2e

# Run tests in specific browser
npm run test:e2e:chrome
npm run test:e2e:firefox
```

### Debugging

When Cypress starts, it will log which credential source is being used:

```
Using APP_IBMI_USERNAME from cypress.env.json
Using APP_IBMI_PASSWORD from cypress.env.json
✓ IBM i credentials loaded successfully for e2e tests
```

Or:

```
Using APP_IBMI_USERNAME from environment variable
Using APP_IBMI_PASSWORD from environment variable
✓ IBM i credentials loaded successfully for e2e tests
```

### Security Notes

⚠️ **IMPORTANT**: Never commit credentials to version control!

- `cypress.env.json` is automatically gitignored
- Use `cypress.env.json.example` as a template (no real credentials)
- For CI/CD, use encrypted secrets or secure environment variables
- Rotate credentials regularly

### Troubleshooting

#### Error: "APP_IBMI_USERNAME is required but not found or empty"

**Solution**: Set credentials using one of the methods above.

#### Error: "Cannot find name 'process'"

**Solution**: This should be resolved automatically. If you see this error, ensure:
- `@types/node` is installed: `npm install --save-dev @types/node`
- `cypress.config.ts` is included in `tsconfig.node.json`

#### Tests fail with authentication errors

**Solution**: 
1. Verify credentials are correct
2. Check that the backend is running
3. Ensure the backend is accessible at the configured `baseUrl`
4. Check console logs for which credential source is being used

### File Structure

```
frontend/
├── cypress/
│   ├── e2e/
│   │   ├── authentication.cy.ts    # Authentication tests
│   │   └── menu-page.cy.ts         # Menu page tests
│   ├── support/
│   │   ├── commands.ts             # Custom cy.login() command
│   │   └── constants.ts            # getCredentials() function
│   └── tsconfig.json               # Cypress TypeScript config
├── cypress.config.ts               # Main Cypress config
└── cypress.env.json                # Your credentials (gitignored)
```

### Custom Commands

#### `cy.login(username?, password?)`

Logs in using credentials from environment variables or custom parameters.

```typescript
// Use credentials from cypress.env.json or environment variables
cy.login();

// Use custom credentials
cy.login('customUser', 'customPass');
```

### Additional Resources

- [Cypress Documentation](https://docs.cypress.io/)
- [Cypress Environment Variables](https://docs.cypress.io/guides/guides/environment-variables)
- [Cypress Best Practices](https://docs.cypress.io/guides/references/best-practices)