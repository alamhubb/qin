const obj = { value: 1 };
Object.defineProperty(obj, "value", { writable: false });
console.log(obj.value);
