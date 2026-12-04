export interface Entry { entryId: string;
machineId: string;
shiftDate: string;
hour: number;
producedQty: number;
rejectedQty: number;
} export interface CreateEntryRequest { machineId: string;
shiftDate: string;
hour: number;
producedQty: number;
rejectedQty: number;
} export interface UpdateEntryRequest { producedQty: number;
rejectedQty: number;
} export interface ApiErrorResponse { timestamp: string;
status: number;
message: string;
}