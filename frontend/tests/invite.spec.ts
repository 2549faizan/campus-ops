import { test, expect } from '@playwright/test';

const API_BASE = process.env.API_PROXY_TARGET ?? 'http://localhost:8081';
const ADMIN_EMAIL = process.env.TEST_ADMIN_EMAIL ?? 'admin@campusops.local';
const ADMIN_PASSWORD = process.env.TEST_ADMIN_PASSWORD ?? 'Admin@123';

test.describe('Invite lifecycle (API + UI)', () => {
  test('create college, create/resend/finalize invite and login as invitee', async ({ page, request }) => {
    // login as admin to get token
    const loginResp = await request.post(`${API_BASE}/api/v1/auth/login`, { data: { email: ADMIN_EMAIL, password: ADMIN_PASSWORD } });
    expect(loginResp.ok()).toBeTruthy();
    const loginJson = await loginResp.json();
    const adminToken = loginJson.data.accessToken;

    const now = Date.now();
    const collegeCode = `TC${now}`;

    // create college
    const createCollege = await request.post(`${API_BASE}/api/v1/colleges`, {
      data: {
        collegeName: `E2E Test College ${now}`,
        collegeCode,
        contactEmail: `e2e+${now}@example.test`,
        contactPhone: '1234567890'
      },
      headers: { Authorization: `Bearer ${adminToken}` }
    });
    if (!createCollege.ok()) {
      console.error('createCollege failed status=', createCollege.status(), 'body=', await createCollege.text());
    }
    expect(createCollege.ok()).toBeTruthy();
    const collegeJson = await createCollege.json();
    const collegeId = collegeJson.data.id;

    // create invite
    const inviteEmail = `dean+${now}@test.local`;
    const createInvite = await request.post(`${API_BASE}/api/v1/colleges/${collegeId}/invites`, {
      data: { inviteeEmail: inviteEmail, inviteeRoleCode: 'DEAN' },
      headers: { Authorization: `Bearer ${adminToken}` }
    });
    if (!createInvite.ok()) {
      console.error('createInvite failed status=', createInvite.status(), 'body=', await createInvite.text());
    }
    expect(createInvite.ok()).toBeTruthy();
    const inviteJson = await createInvite.json();
    const originalToken = inviteJson.data.inviteToken;
    const inviteId = inviteJson.data.invite.id;

    // resend invite -> should produce a new token
    const resend = await request.post(`${API_BASE}/api/v1/colleges/${collegeId}/invites/${inviteId}/resend`, {
      headers: { Authorization: `Bearer ${adminToken}` }
    });
    if (!resend.ok()) {
      console.error('resend failed status=', resend.status(), 'body=', await resend.text());
    }
    expect(resend.ok()).toBeTruthy();
    const resendJson = await resend.json();
    expect(resendJson.data.inviteToken).toBeTruthy();
    expect(resendJson.data.inviteToken).not.toEqual(originalToken);
    const newToken = resendJson.data.inviteToken;

    // finalize invite via UI (frontend flow)
    await page.goto(`/invites/accept?token=${encodeURIComponent(newToken)}`);
    await page.fill('input[type="password"]', 'DeanPass@123');
    // second password input is the next password field
    const passwordFields = await page.$$('input[type="password"]');
    if (passwordFields.length >= 2) {
      await passwordFields[1].fill('DeanPass@123');
    }
    await page.click('button:has-text("Create account")');

    // wait for redirect to onboarding/profile (or fallback to sign-in link)
    await page.waitForURL('**/onboarding/profile', { timeout: 7000 }).catch(() => {});
    expect(page.url()).toContain('/onboarding/profile');

    // login via API as created user to verify account creation
    const deanLogin = await request.post(`${API_BASE}/api/v1/auth/login`, {
      data: { email: inviteEmail, password: 'DeanPass@123' }
    });
    expect(deanLogin.ok()).toBeTruthy();
    const deanJson = await deanLogin.json();
    expect(deanJson.data.accessToken).toBeTruthy();
  });

  test('revoked invite cannot be finalized', async ({ request }) => {
    const loginResp = await request.post(`${API_BASE}/api/v1/auth/login`, { data: { email: ADMIN_EMAIL, password: ADMIN_PASSWORD } });
    expect(loginResp.ok()).toBeTruthy();
    const loginJson = await loginResp.json();
    const adminToken = loginJson.data.accessToken;

    const now = Date.now();
    const collegeCode = `TR${now}`;

    // create college
    const createCollege = await request.post(`${API_BASE}/api/v1/colleges`, {
      data: {
        collegeName: `E2E Revoke College ${now}`,
        collegeCode,
        contactEmail: `e2e-revoke+${now}@example.test`,
        contactPhone: '1234567890'
      },
      headers: { Authorization: `Bearer ${adminToken}` }
    });
    if (!createCollege.ok()) {
      console.error('createCollege(revoke flow) failed status=', createCollege.status(), 'body=', await createCollege.text());
    }
    expect(createCollege.ok()).toBeTruthy();
    const collegeId = (await createCollege.json()).data.id;

    // create invite
    const inviteEmail = `deanrev+${now}@test.local`;
    const createInvite = await request.post(`${API_BASE}/api/v1/colleges/${collegeId}/invites`, {
      data: { inviteeEmail: inviteEmail, inviteeRoleCode: 'DEAN' },
      headers: { Authorization: `Bearer ${adminToken}` }
    });
    expect(createInvite.ok()).toBeTruthy();
    const ci = await createInvite.json();
    const inviteToken = ci.data.inviteToken;
    const inviteId = ci.data.invite.id;

    // revoke
    const revoke = await request.post(`${API_BASE}/api/v1/colleges/${collegeId}/invites/${inviteId}/revoke`, {
      headers: { Authorization: `Bearer ${adminToken}` }
    });
    expect(revoke.ok()).toBeTruthy();
    const revokeJson = await revoke.json();
    // inviteStatus should be REVOKED
    expect(revokeJson.data.inviteStatus).toBe('REVOKED' || revokeJson.data.inviteStatus);

    // attempt finalize should fail
    const finalize = await request.post(`${API_BASE}/api/v1/invites/finalize`, { data: { inviteToken, password: 'Nope@123' } });
    expect(finalize.ok()).toBeFalsy();
  });
});
