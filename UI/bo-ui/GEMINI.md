# Customer Page Development Guide

This document outlines the established coding conventions and architectural patterns for creating new pages, specifically for the "Customer" section. To ensure consistency and maintainability, all new development should adhere to the structure and practices observed in the existing `src/pages/system/**` modules.

## 1. Core Architectural Pattern: Hook-Centric Logic

The core logic of each page is encapsulated within a custom React hook, typically named `use<PageName>Management.ts`. This hook is responsible for:

-   Managing all page-specific state (form inputs, search parameters, data table selections, etc.).
-   Handling user interactions and events (e.g., `handleChange`, `submitForm`, `handleRowSelect`).
-   Defining the structure and configuration for data tables (`dtColumns`).
-   Interacting with data services for API requests.

**Example:**
A new page, `Customer.tsx`, should be accompanied by a hook, `useCustomerManagement.ts`.

## 2. File Structure

New pages and their related logic should be organized as follows:

```
src
├── hooks
│   └── customer
│       ├── useCustomerManagement.ts   // Logic for the main customer list page
│       └── useCustomerDetail.ts       // Logic for the customer detail/edit page
└── pages
    └── customer
        ├── Customer.tsx               // Main customer list page component
        └── CustomerDetail.tsx         // Customer detail/edit page component
```

-   **Page Components (`/pages/customer`):** These files should contain primarily JSX for the UI structure. They should be lightweight and delegate all logic to the corresponding hook.
-   **Hooks (`/hooks/customer`):** These files contain the business logic for the pages.

## 3. Page Component Structure (`Customer.tsx`)

Page components should follow this general structure:

1.  **Import necessary components and hooks.**
2.  **Instantiate the management hook** to get state and functions.
3.  **Handle page history** using `useLocation` and `usePageHistoryStore`.
4.  **Render the UI** using the project's shared components (`PageTitle`, `PageContent`, `Form`, `ApiDataTableSWR`, etc.).

### Example: `Customer.tsx`

```typescript
// 1. Imports
import { ApiDataTableSWR, Form, FormField, FormInput, FormRow, PageContent, PageTitle, SearchFormBtns } from '@/components';
import { useCustomerManagement } from '@/hooks/customer/useCustomerManagement';
import { usePageHistoryStore } from '@store/usePageHistoryStore';
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide';
import React, { useEffect } from 'react';
import { useLocation } from 'react-router-dom';

function Page() {
  // 2. Instantiate Hook
  const {
    pageTitle,
    values,
    searchParam,
    dtColumns,
    customerService,
    handleChange,
    submitForm,
    handleInitialize,
  } = useCustomerManagement();

  // 3. Handle Page History
  const { pathname } = useLocation();
  const { pageHistoryUpdate } = usePageHistoryStore();

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname });
  }, [pathname]);

  // 4. Render UI
  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* Search Form */}
          <Form>
            <FormRow>
              <FormField label='고객명'>
                <FormInput name='customerName' value={values.customerName ?? ''''} onChange={handleChange} />
              </FormField>
              {/* ... other form fields */}
            </FormRow>
          </Form>
          <SearchFormBtns submitForm={submitForm} initialize={handleInitialize} />
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          {/* Data Table */}
          <ApiDataTableSWR
            api={customerService.getCustomers}
            params={searchParam}
            columns={dtColumns}
            dataKey='customerId'
            // ... other props
          />
        </TwPgContentInner>
      </PageContent>
    </>
  );
}

export default Page;
```

## 4. Custom Hook Structure (`useCustomerManagement.ts`)

The management hook is the brain of the page.

### Example: `useCustomerManagement.ts`

```typescript
import { useState, useMemo } from 'react';
import { ColumnProps } from 'primereact/column';
import customerService from '@/core/services/customer/customer.service'; // Assuming service exists

// Define the shape of your form values
interface SearchFormValues {
  customerName: string;
  // ... other fields
}

export const useCustomerManagement = () => {
  const pageTitle = '고객관리';

  // State for form inputs
  const [values, setValues] = useState<SearchFormValues>({ customerName: '' });

  // State for API query parameters
  const [searchParam, setSearchParam] = useState<SearchFormValues | undefined>(undefined);

  // Event handler for form input changes
  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setValues(prev => ({ ...prev, [name]: value }));
  };

  // Form submission handler
  const submitForm = () => {
    setSearchParam(values);
  };

  // Form reset handler
  const handleInitialize = () => {
    setValues({ customerName: '' });
    setSearchParam(undefined);
  };

  // Data table column definitions
  const dtColumns = useMemo((): ColumnProps[] => [
    { field: 'customerName', header: '고객명' },
    { field: 'contact', header: '연락처' },
    // ... other columns
  ], []);

  // Return all state and functions needed by the page component
  return {
    pageTitle,
    values,
    searchParam,
    dtColumns,
    customerService, // Pass the service for ApiDataTableSWR
    handleChange,
    submitForm,
    handleInitialize,
  };
};
```

## 5. Key Components & Usage

-   **`<PageTitle pageTitle={...} />`**: Sets the main title of the page.
-   **`<PageContent type='list'>`**: The main container for page content. Use `type='list'` for search/table pages and omit for detail/form pages.
-   **`<TwPgContentInner>`**: A styled container for content sections.
-   **`<Form>`**: Wrapper for search forms.
-   **`<FormRow>`**, **`<FormField>`**, **`<FormInput>`**, **`<FormSelect>`**, etc.: Used to build forms consistently.
-   **`<SearchFormBtns submitForm={...} initialize={...} />`**: Standard search and reset buttons.
-   **`<TwDivLine />`**: A visual separator line.
-   **`<ApiDataTableSWR api={...} params={...} />`**: The primary component for displaying data. It handles fetching (via SWR), pagination, and rendering.
    -   `api`: The service function to call for data (e.g., `customerService.getCustomers`).
    -   `params`: The state object containing query parameters. The table will automatically refetch when this object changes.

By following these patterns, new pages for the "Customer" section will integrate seamlessly into the existing application architecture.
