/**
 * Service Operation Configuration
 * This file defines available services for the Service Operation page.
 * Generated automatically - do not edit manually.
 */

import { ServiceOperation } from '../../types/service';

/**
 * Service configuration registry
 *
 * To add a new service:
 * 1. Import the contract-generated service object
 * 2. Add a new ServiceOperation object to this array
 * 3. Define the service methods with handlers
 *
 * The UI will automatically render the new service tab and methods.
 */
export const serviceOperations: ServiceOperation[] = [];

/**
 * Get service operation configuration by ID
 */
export const getServiceOperation = (id: string): ServiceOperation | undefined => {
  return serviceOperations.find(operation => operation.id === id);
};

/**
 * Get all service operation IDs
 */
export const getServiceOperationIds = (): string[] => {
  return serviceOperations.map(operation => operation.id);
};
