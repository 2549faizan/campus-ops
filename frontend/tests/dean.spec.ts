import { test, expect } from '@playwright/test';

const API_BASE = process.env.API_PROXY_TARGET ?? 'http://localhost:8081';
const ADMIN_EMAIL = process.env.TEST_ADMIN_EMAIL ?? 'admin@campusops.local';
const ADMIN_PASSWORD = process.env.TEST_ADMIN_PASSWORD ?? 'Admin@123';

test.describe('Dean UI and profile onboarding', () => {
  test('create dean via invite finalize, login via dean UI and complete profile', async ({ page, request }) => {
    // login as admin
    const loginResp = await request.post(`${API_BASE}/api/v1/auth/login`, { data: { email: ADMIN_EMAIL, password: ADMIN_PASSWORD } });
    expect(loginResp.ok()).toBeTruthy();
    const adminToken = (await loginResp.json()).data.accessToken;

    const now = Date.now();
    const collegeCode = `D${now}`;

    // create college
    const createCollege = await request.post(`${API_BASE}/api/v1/colleges`, {
      data: {
        collegeName: `Dean E2E ${now}`,
        collegeCode,
        contactEmail: `dean-e2e+${now}@example.test`,
        contactPhone: '1234567890'
      },
      headers: { Authorization: `Bearer ${adminToken}` }
    });
    expect(createCollege.ok()).toBeTruthy();
    const collegeId = (await createCollege.json()).data.id;

    // create invite
    const inviteEmail = `deanui+${now}@test.local`;
    const createInvite = await request.post(`${API_BASE}/api/v1/colleges/${collegeId}/invites`, {
      data: { inviteeEmail: inviteEmail, inviteeRoleCode: 'DEAN' },
      headers: { Authorization: `Bearer ${adminToken}` }
    });
    expect(createInvite.ok()).toBeTruthy();
    const inviteToken = (await createInvite.json()).data.inviteToken;

    // finalize invite via API to create user quickly
    const finalize = await request.post(`${API_BASE}/api/v1/invites/finalize`, {
      data: { inviteToken, password: 'DeanUI@123' }
    });
    expect(finalize.ok()).toBeTruthy();

    // Now use the Dean login UI
    await page.goto('/login/dean');
    await page.fill('input[type="email"]', inviteEmail);
    await page.fill('input[type="password"]', 'DeanUI@123');
    await page.click('button:has-text("Sign in as Dean")');

    // Ensure signed in then navigate to Dean dashboard
    await page.waitForTimeout(500);
    await page.goto('/dean/dashboard');
    await page.waitForSelector('text=Dean Dashboard', { timeout: 5000 });
    await expect(page.locator('text=Dean Dashboard')).toBeVisible();

    // Go to profile onboarding and fill details
    await page.goto('/onboarding/profile');
    await page.fill('input[placeholder="Full name"] , input:label("Full name") , input', 'Dr Dean Test').catch(() => {});
    // fallback selectors: use label ordering
    const fullInput = await page.$('label:has-text("Full name") input');
    if (fullInput) await fullInput.fill('Dr Dean Test');

    const phoneInput = await page.$('label:has-text("Phone") input');
    if (phoneInput) await phoneInput.fill('9876543210');

    const avatarInput = await page.$('label:has-text("Avatar URL") input');
    if (avatarInput) await avatarInput.fill('https://example.test/avatar.png');

    await page.click('button:has-text("Save profile")');
    await page.waitForSelector('text=Profile saved', { timeout: 5000 });
    await expect(page.locator('text=Profile saved')).toBeVisible();
  });
});
