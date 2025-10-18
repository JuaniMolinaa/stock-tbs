import React, { useEffect, useMemo, useState } from "react";
import IphoneService from "../services/IphoneService";
import { Link } from "react-router-dom";

// ----- helpers de fecha/hora -----
const fmt = new Intl.DateTimeFormat(undefined, {
  year: "numeric",
  month: "2-digit",
  day: "2-digit",
  hour: "2-digit",
  minute: "2-digit",
});

function toISO(dateLike, timeLike) {
  if (!dateLike && !timeLike) return null;

  let d = dateLike ? String(dateLike).trim() : "";
  // DD-MM-YYYY -> YYYY-MM-DD
  if (/^\d{2}-\d{2}-\d{4}$/.test(d)) {
    const [dd, mm, yyyy] = d.split("-");
    d = `${yyyy}-${mm}-${dd}`;
  }

  let t = timeLike ? String(timeLike).trim() : "";
  if (/^\d{2}:\d{2}$/.test(t)) t = `${t}:00`;

  if (d && !t) return d;
  if (!d && t) return null;
  return `${d}T${t}`;
}

function fmtDT(v) {
  if (!v) return "—";
  const d = new Date(v);
  return isNaN(d.getTime()) ? "—" : fmt.format(d);
}
function normalizeRow(r) {
  const modelo = r.modelo ?? r.model ?? "";
  const imei = r.imei ?? r.IMEI ?? r.serial ?? "";

  // Creación: usa columnas actuales de tu DB
  const created =
    toISO(r.fecha, r.hora) ??
    r.created_at ??
    toISO(r.fecha_creacion, r.hora_creacion) ??
    r.createdAt;

  // Última actualización (unifica modificación/venta)
  const last =
    toISO(r.fechaModificacion, r.horaModificacion) ?? // 👈 PRIORIDAD 1
    r.updated_at ?? // 👈 si usás DATETIME
    r.sold_at ?? // opcional
    toISO(r.fecha_venta, r.hora_venta) ?? // opcional
    r.updatedAt ??
    r.soldAt ??
    null;

  return { ...r, modelo, imei, created, last };
}

// convierte "YYYY-MM-DD" a [00:00:00, 23:59:59]
function dayRange(dateStr) {
  if (!dateStr) return [null, null];
  const start = new Date(`${dateStr}T00:00:00`);
  const end = new Date(`${dateStr}T23:59:59.999`);
  return [start, end];
}

function ListRegister() {
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true);
  const [err, setErr] = useState(null);

  // filtros

  const [fromDate, setFromDate] = useState("");
  const [toDate, setToDate] = useState("");
  const [searchImei, setSearchImei] = useState("");

  useEffect(() => {
    (async () => {
      try {
        // Si tu API ya filtra por fecha, pasá query params acá en lugar de filtrar en el front
        const res = await IphoneService.getAllIphones("", "", "");
        const data = Array.isArray(res?.data) ? res.data.map(normalizeRow) : [];
        setRows(data);
      } catch (e) {
        setErr(e?.message || "Error al cargar registros");
      } finally {
        setLoading(false);
      }
    })();
  }, []);

const filtered = useMemo(() => {
  const [fromStart] = dayRange(fromDate);
  const [, toEnd]   = dayRange(toDate);

  // función: ¿esta fecha cae en el rango?
  const inRange = (iso) => {
    if (!iso) return false;                     // ← clave: null/undefined NO incluye
    const t = new Date(iso).getTime();
    if (Number.isNaN(t)) return false;          // inválida → no incluye
    if (fromStart && t < fromStart.getTime()) return false;
    if (toEnd && t > toEnd.getTime()) return false;
    return true;
  };

  return rows.filter((r) => {
    // filtro por IMEI (contiene)
    if (searchImei.trim()) {
      const needle = searchImei.trim().toLowerCase();
      if (!String(r.imei || "").toLowerCase().includes(needle)) return false;
    }

    // si NO hay rango, no filtramos por fechas
    if (!fromStart && !toEnd) return true;

    const createdOK = inRange(r.created);
    const lastOK    = inRange(r.last);

    // incluir solo si al menos una de las dos fechas está dentro del rango
    return createdOK || lastOK;
  });
}, [rows, fromDate, toDate, searchImei]);


  const ordered = useMemo(() => {
    return [...filtered].sort((a, b) => {
      const ta = a.last
        ? new Date(a.last).getTime()
        : a.created
        ? new Date(a.created).getTime()
        : 0;
      const tb = b.last
        ? new Date(b.last).getTime()
        : b.created
        ? new Date(b.created).getTime()
        : 0;
      return tb - ta; // más recientes arriba
    });
  }, [filtered]);

  const clearFilters = () => {
    setFromDate("");
    setToDate("");
    setSearchImei("");
  };

  if (loading) return <div className="p-3">Cargando…</div>;
  if (err) return <div className="alert alert-danger m-3">Error: {err}</div>;

  return (
    <div className="container-fluid text-center">
      <h2 className="text-center">Registros</h2>

      <div className="d-flex mb-2 gap-2 flex-wrap align-items-end">
        <Link to="/iphones" className="btn btn-secondary me-2">
          Volver a Vista Admin
        </Link>

        {/* Filtros */}
        <div className="d-flex gap-2 flex-wrap ms-auto">
          <div className="d-flex flex-column">
            <label className="form-label text-start mb-1">Desde</label>
            <input
              type="date"
              className="form-control"
              value={fromDate}
              onChange={(e) => setFromDate(e.target.value)}
              max={toDate || ""} // 👉 no deja elegir más allá de "hasta"
            />
          </div>

          <div className="d-flex flex-column">
            <label className="form-label text-start mb-1">Hasta</label>
            <input
              type="date"
              className="form-control"
              value={toDate}
              onChange={(e) => setToDate(e.target.value)}
              min={fromDate || ""} // 👉 no deja elegir antes de "desde"
            />
          </div>

          <div className="d-flex flex-column">
            <label className="form-label text-start mb-1">Buscar IMEI</label>
            <input
              type="text"
              className="form-control"
              placeholder="IMEI contiene…"
              value={searchImei}
              onChange={(e) => setSearchImei(e.target.value)}
              style={{ minWidth: 180 }}
            />
          </div>

          <button className="btn btn-outline-secondary" onClick={clearFilters}>
            Limpiar filtros
          </button>
        </div>
      </div>

      <div className="table-responsive">
        <table className="table table-bordered table-striped table-responsive-font">
          <thead>
            <tr>
              <th className="text-center">MODELO</th>
              <th className="text-center">IMEI</th>
              <th className="text-center">CREACIÓN</th>
              <th className="text-center">ÚLTIMA ACTUALIZACIÓN</th>
            </tr>
          </thead>
          <tbody>
            {ordered.length === 0 ? (
              <tr>
                <td colSpan={4} className="text-center">
                  No hay registros.
                </td>
              </tr>
            ) : (
              ordered.map((r, i) => (
                <tr key={r.id ?? i}>
                  <td>{r.modelo}</td>
                  <td>{r.imei}</td>
                  <td>{fmtDT(r.created)}</td>
                  <td>{fmtDT(r.last)}</td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}

export default ListRegister;
export { ListRegister };
