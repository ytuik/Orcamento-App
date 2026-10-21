import clsx from 'clsx';
import React from "react";
import { formatCurrency } from "@/utils/formatCurrency.ts";

interface AccountCardProps {
    name: string;
    balance: number;
    color?: string;
    className?: string;
    onClick?: () => void;
    children?: React.ReactNode
}

export const AccountCard = ({ name, balance, color,className, onClick, children }: AccountCardProps) => {
    return (
        <div
            className={clsx(
                "bg-zinc-900 rounded-lg min-w-220 p-4 cursor-pointer",
                "hover-card-lift",
                className,
                color? `border-f-t border-4 border-${color}` : 'border-f border-zinc-700'
            )}
            onClick={onClick}
        >
            <div className="d-flex flex-column">
                <h4 className="text-zinc-200 fw-semibold mb-2">{name}</h4>
                <div className="mt-auto">
                    <span className="label-small text-zinc-400">Saldo atual</span>
                    <p className="fw-bold fs-5 mb-0 text-purple">
                        {formatCurrency(balance)}
                    </p>
                </div>
            {children}
            </div>
        </div>
    );
}