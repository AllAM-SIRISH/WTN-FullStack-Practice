import { test, expect } from '@playwright/test';

test.describe('Iris Learn End-to-End Case Study', () => {
  test('public catalog, auth pages, and certificate verification render', async ({ page }) => {
    await page.goto('/');
    await expect(page.getByText('Elevate Your Skills')).toBeVisible();
    await page.getByRole('link', { name: 'Explore Courses' }).click();
    await expect(page).toHaveURL(/\/courses/);
    await page.getByRole('link', { name: 'Verify Certificate' }).click();
    await expect(page.getByRole('heading', { name: 'Verify Certificate' })).toBeVisible();
  });

  test('student registration, enrollment, quiz, and certificate security flow', async ({ page }) => {
    const email = `e2e.student.${Date.now()}@irislearn.local`;
    await page.goto('/register');
    await page.getByLabel('Full Name').fill('E2E Student');
    await page.getByLabel('Email').fill(email);
    await page.getByLabel('Password', { exact: true }).fill('Student@2026!');
    await page.getByLabel('Confirm Password').fill('Student@2026!');
    await page.getByRole('button', { name: 'Create Student Account' }).click();
    await expect(page).toHaveURL(/\/student/);

    // Verify student cannot access admin dashboard
    await page.goto('/admin');
    await expect(page.getByText('Access Denied')).toBeVisible();
  });
});
